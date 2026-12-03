package com.aibuilder.api.catalog;

import com.aibuilder.api.AiBuilderApiApplication;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestContextManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ComponentCatalogHttpTest {
    private static final String PATH = "/api/v1/components";
    private static TestContextManager testContextManager;
    private static MockMvc mvc;

    @BeforeAll
    static void startApplication() {
        // Spring's JUnit extension requires JUnit 6. Bootstrap Boot's test context directly on JUnit 5.
        testContextManager = new TestContextManager(BootConfiguration.class);
        var application = (WebApplicationContext) testContextManager.getTestContext().getApplicationContext();
        mvc = MockMvcBuilders.webAppContextSetup(application).build();
    }

    @AfterAll
    static void closeApplication() {
        if (testContextManager != null) {
            testContextManager.getTestContext().markApplicationContextDirty(DirtiesContext.HierarchyMode.EXHAUSTIVE);
        }
    }

    @SpringBootTest(classes = AiBuilderApiApplication.class)
    static class BootConfiguration {
    }

    @Test
    void createsReadsAndListsInIdOrderWithoutOverwriting() throws Exception {
        create("z-entry", "Last");
        create("a-entry", "First");

        mvc.perform(get(PATH + "/a-entry"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(manifest("a-entry", "First")));
        mvc.perform(get(PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("a-entry"))
                .andExpect(jsonPath("$[1].id").value("z-entry"));
        mvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON)
                        .content(manifest("a-entry", "Replacement")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COMPONENT_ALREADY_EXISTS"));
        mvc.perform(get(PATH + "/a-entry"))
                .andExpect(jsonPath("$.name").value("First"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{", "[]", "{\"extra\":true}", "{\"id\":\"first\",\"id\":\"second\"}", "{} {}"
    })
    void rejectsMalformedOrUnexpectedBodies(String body) throws Exception {
        mvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.fieldErrors").isEmpty());
    }

    @Test
    void reportsInvalidValuesByField() throws Exception {
        mvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON).content("""
                {"id":"Bad ID","name":123,"version":"\u00A0","type":"skill"}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.id").isString())
                .andExpect(jsonPath("$.fieldErrors.name").isString())
                .andExpect(jsonPath("$.fieldErrors.version").isString())
                .andExpect(jsonPath("$.fieldErrors.type").isString())
                .andExpect(jsonPath("$.fieldErrors.description").isString());
    }

    @Test
    void reportsUnknownId() throws Exception {
        mvc.perform(get(PATH + "/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COMPONENT_NOT_FOUND"));
    }

    @Test
    void requiresJsonContentType() throws Exception {
        mvc.perform(post(PATH).contentType(MediaType.TEXT_PLAIN).content(manifest("plain", "Plain")))
                .andExpect(status().isUnsupportedMediaType());
        mvc.perform(get(PATH).accept(MediaType.TEXT_HTML))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    void rejectsUnexpectedHostAndPostOrigin() throws Exception {
        mvc.perform(get(PATH).with(request -> {
                    request.setServerName("external.invalid");
                    return request;
                }))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN_REQUEST"));
        mvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.ORIGIN, "http://external.invalid")
                        .content(manifest("forbidden", "Forbidden")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN_REQUEST"))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        mvc.perform(get(PATH + "/forbidden")).andExpect(status().isNotFound());
    }

    @Test
    void allowsDevelopmentProxyOriginWithoutGrantingCors() throws Exception {
        mvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                        .content(manifest("zz-proxy-entry", "Proxy")))
                .andExpect(status().isCreated())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        mvc.perform(options(PATH)
                        .header(HttpHeaders.ORIGIN, "http://external.invalid")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    private void create(String id, String name) throws Exception {
        String body = manifest(id, name);
        mvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, PATH + "/" + id))
                .andExpect(content().json(body));
    }

    private static String manifest(String id, String name) {
        return """
                {"id":"%s","name":"%s","version":"preview","type":"SKILL","description":"Example"}
                """.formatted(id, name);
    }
}
