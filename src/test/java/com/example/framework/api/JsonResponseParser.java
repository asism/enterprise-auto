package com.example.framework.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;


/** Central Jackson-based parser for JSON returned by REST APIs. */
public final class JsonResponseParser {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private JsonResponseParser() {}

    /** Parse a successful API response into a typed DTO/record. */
    public static <T> T parse(Response response, Class<T> targetType) {
        ensureSuccessfulJsonResponse(response);
        try {
            return MAPPER.readValue(response.asString(), targetType);
        } catch (JsonProcessingException e) {
            throw parsingException(response, targetType.getSimpleName(), e);
        }
    }

    /** Parse a successful API response into a generic type, e.g. List&lt;PostResponse&gt;. */
    public static <T> T parse(Response response, TypeReference<T> typeReference) {
        ensureSuccessfulJsonResponse(response);
        try {
            return MAPPER.readValue(response.asString(), typeReference);
        } catch (JsonProcessingException e) {
            throw parsingException(response, typeReference.getType().getTypeName(), e);
        }
    }

    /** Parse a successful API response into a Jackson tree for dynamic/unknown schemas. */
    public static JsonNode parseTree(Response response) {
        ensureSuccessfulJsonResponse(response);
        try {
            return MAPPER.readTree(response.asString());
        } catch (JsonProcessingException e) {
            throw parsingException(response, "JsonNode", e);
        }
    }

    /** Parse raw JSON text when the source is not a Rest Assured Response. */
    public static <T> T parse(String json, Class<T> targetType) {
        try {
            return MAPPER.readValue(json, targetType);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Unable to parse JSON into " + targetType.getSimpleName(), e);
        }
    }

    /** Convert a DTO, map, or JsonNode into JSON text. */
    public static String toJson(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Unable to serialize object to JSON", e);
        }
    }

    /** Pretty-print a DTO, map, or JsonNode as JSON. */
    public static String toPrettyJson(Object value) {
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Unable to serialize object to formatted JSON", e);
        }
    }

    private static void ensureSuccessfulJsonResponse(Response response) {
        if (response == null) {
            throw new IllegalArgumentException("API response must not be null");
        }
        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            throw new IllegalStateException("Cannot parse unsuccessful API response. HTTP status: " + status);
        }
        String contentType = response.getContentType();
        if (contentType == null || !contentType.toLowerCase().contains("json")) {
            throw new IllegalStateException("Expected a JSON response but received Content-Type: " + contentType);
        }
    }

    private static IllegalArgumentException parsingException(Response response, String target, Exception cause) {
        return new IllegalArgumentException(
                "Invalid JSON response. HTTP status: " + response.statusCode() + ", target type: " + target,
                cause);
    }
}
