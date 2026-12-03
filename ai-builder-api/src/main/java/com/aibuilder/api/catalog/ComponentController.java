package com.aibuilder.api.catalog;

import com.aibuilder.core.ComponentManifest;
import com.aibuilder.core.ComponentType;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@RestController
@RequestMapping(path = ComponentController.PATH, produces = MediaType.APPLICATION_JSON_VALUE)
class ComponentController {

    static final String PATH = "/api/v1/components";
    private static final Set<String> FIELDS = Set.of("id", "name", "version", "type", "description");
    private static final Pattern ID_PATTERN = Pattern.compile("[a-z0-9]+(?:-[a-z0-9]+)*");
    private static final Pattern BLANK_TEXT = Pattern.compile("\\p{IsWhite_Space}*");

    private final ComponentCatalog catalog;

    ComponentController(ComponentCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    List<ComponentManifest> list() {
        return catalog.list();
    }

    @GetMapping("/{id}")
    ResponseEntity<?> get(@PathVariable String id) {
        return catalog.find(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "COMPONENT_NOT_FOUND", "Component not found."));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<?> create(@RequestBody JsonNode body) {
        if (!body.isObject() || !FIELDS.containsAll(body.propertyNames())) {
            return invalidRequest();
        }

        Map<String, String> errors = new LinkedHashMap<>();
        String id = readText(body, "id", 64, errors);
        if (id != null && !ID_PATTERN.matcher(id).matches()) {
            errors.put("id", "Use lowercase letters, digits, and single internal hyphens.");
        }
        String name = readText(body, "name", 120, errors);
        String version = readText(body, "version", 64, errors);
        ComponentType type = readType(body, errors);
        String description = readText(body, "description", 1000, errors);

        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiError("VALIDATION_FAILED", "Component fields are invalid.", errors));
        }
        ComponentManifest manifest = new ComponentManifest(id, name, version, type, description);
        if (!catalog.create(manifest)) {
            return error(HttpStatus.CONFLICT, "COMPONENT_ALREADY_EXISTS", "Component already exists.");
        }
        return ResponseEntity.created(URI.create(PATH + "/" + id)).body(manifest);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> invalidRequest() {
        return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Request body must be a valid component JSON object.");
    }

    private static String readText(JsonNode body, String field, int maxLength, Map<String, String> errors) {
        JsonNode node = body.get(field);
        if (node == null || !node.isString()) {
            errors.put(field, "Must be a string.");
            return null;
        }
        String value = node.stringValue();
        if (value.length() > maxLength || BLANK_TEXT.matcher(value).matches()) {
            errors.put(field, "Must be nonblank and at most " + maxLength + " characters.");
            return null;
        }
        return value;
    }

    private static ComponentType readType(JsonNode body, Map<String, String> errors) {
        JsonNode node = body.get("type");
        if (node != null && node.isString()) {
            try {
                return ComponentType.valueOf(node.stringValue());
            } catch (IllegalArgumentException ignored) {
                // Report the allowed values without returning the rejected value.
            }
        }
        errors.put("type", "Must be SKILL, MCP_SERVER, or HARNESS.");
        return null;
    }

    private static ResponseEntity<ApiError> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ApiError(code, message, Map.of()));
    }

    record ApiError(String code, String message, Map<String, String> fieldErrors) {
    }
}
