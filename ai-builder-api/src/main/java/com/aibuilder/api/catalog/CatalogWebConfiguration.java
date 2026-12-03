package com.aibuilder.api.catalog;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

@Configuration(proxyBeanMethods = false)
class CatalogWebConfiguration implements WebMvcConfigurer {

    private static final Set<String> LOOPBACK_HOSTS = Set.of("127.0.0.1", "localhost");
    private static final Set<String> DEVELOPMENT_ORIGINS = Set.of(
            "http://127.0.0.1:4200", "http://localhost:4200");

    private final JsonMapper jsonMapper;

    CatalogWebConfiguration(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
                    throws IOException {
                if (LOOPBACK_HOSTS.contains(request.getServerName()) && hasAllowedOrigin(request)) {
                    return true;
                }
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                jsonMapper.writeValue(response.getOutputStream(),
                        new ComponentController.ApiError("FORBIDDEN_REQUEST", "Request is not allowed.", Map.of()));
                return false;
            }
        }).addPathPatterns(ComponentController.PATH, ComponentController.PATH + "/**");
    }

    private static boolean hasAllowedOrigin(HttpServletRequest request) {
        var origins = request.getHeaders(HttpHeaders.ORIGIN);
        if (!"POST".equals(request.getMethod()) || !origins.hasMoreElements()) {
            return true;
        }
        String origin = origins.nextElement();
        int port = request.getLocalPort();
        String portSuffix = port == 80 ? "" : ":" + port;
        String apiOrigin = "http://" + request.getServerName() + portSuffix;
        return !origins.hasMoreElements() && (DEVELOPMENT_ORIGINS.contains(origin) || apiOrigin.equals(origin));
    }
}
