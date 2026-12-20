package com.example.framework.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import io.restassured.response.Response;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/** Reusable JSON Schema contract validator for API responses and raw JSON payloads. */
public final class JsonSchemaValidator {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final JsonSchemaFactory FACTORY =
            JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
    private static final ConcurrentMap<String, JsonSchema> SCHEMA_CACHE = new ConcurrentHashMap<>();

    private JsonSchemaValidator() {}

    /** Validate a successful JSON API response against a classpath schema. */
    public static void validate(Response response, String schemaResource) {
        if (response == null) {
            throw new IllegalArgumentException("API response must not be null");
        }
        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            throw new AssertionError("Cannot contract-validate unsuccessful response. HTTP status: " + status);
        }
        String contentType = response.getContentType();
        if (contentType == null || !contentType.toLowerCase().contains("json")) {
            throw new AssertionError("Expected JSON response but received Content-Type: " + contentType);
        }
        validateJson(response.asString(), schemaResource);
    }

    /** Validate raw JSON; useful for unit tests and validating saved payloads. */
    public static void validateJson(String json, String schemaResource) {
        if (json == null || json.isBlank()) {
            throw new AssertionError("JSON response body is empty");
        }
        try {
            JsonNode payload = MAPPER.readTree(json);
            Set<ValidationMessage> errors = schema(schemaResource).validate(payload);
            if (!errors.isEmpty()) {
                String details = errors.stream()
                        .map(ValidationMessage::getMessage)
                        .sorted()
                        .collect(Collectors.joining("\n - ", " - ", ""));
                throw new AssertionError("JSON contract validation failed for schema '"
                        + schemaResource + "':\n" + details);
            }
        } catch (IOException e) {
            throw new AssertionError("Response body is not valid JSON", e);
        }
    }

    private static JsonSchema schema(String resource) {
        if (resource == null || resource.isBlank() || resource.startsWith("/")
                || resource.contains("..") || resource.contains("\\")) {
            throw new IllegalArgumentException("Schema must be a safe classpath resource path, e.g. schemas/posts/post.schema.json");
        }
        return SCHEMA_CACHE.computeIfAbsent(resource, key -> {
            try (InputStream stream = Thread.currentThread().getContextClassLoader().getResourceAsStream(key)) {
                if (stream == null) {
                    throw new IllegalArgumentException("JSON schema resource not found: " + key);
                }
                return FACTORY.getSchema(stream);
            } catch (IOException e) {
                throw new IllegalStateException("Unable to load JSON schema: " + key, e);
            }
        });
    }
}
