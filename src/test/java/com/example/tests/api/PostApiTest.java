package com.example.tests.api;

import com.example.framework.api.ApiClient;
import com.example.framework.context.TenantAwareTest;
import com.example.framework.api.JsonResponseParser;
import com.example.framework.api.JsonSchemaValidator;
import com.example.framework.models.CreatePostRequest;
import com.example.framework.models.PostResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class PostApiTest extends TenantAwareTest {
    private final ApiClient api = new ApiClient();

    @Test(groups = {"api", "smoke"})
    public void getPostParsesJsonIntoTypedRecord() {
        Response response = api.get("/posts/1");
        Assert.assertEquals(response.statusCode(), 200);
        JsonSchemaValidator.validate(response, "schemas/posts/post-response.schema.json");

        PostResponse post = JsonResponseParser.parse(response, PostResponse.class);
        Assert.assertEquals(post.id(), 1);
        Assert.assertEquals(post.userId(), 1);
        Assert.assertNotNull(post.title());
        Assert.assertNotNull(post.body());
    }

    @Test(groups = {"api", "regression"})
    public void createPostParsesCreatedJsonResponse() {
        CreatePostRequest request =
                new CreatePostRequest(1, "Framework test", "Created from Rest Assured");

        Response response = api.post("/posts", request);
        Assert.assertEquals(response.statusCode(), 201);
        JsonSchemaValidator.validate(response, "schemas/posts/post-response.schema.json");

        PostResponse created = JsonResponseParser.parse(response, PostResponse.class);
        Assert.assertEquals(created.title(), "Framework test");
        Assert.assertEquals(created.userId(), 1);
        Assert.assertEquals(created.body(), "Created from Rest Assured");
    }

    @Test(groups = {"api", "regression"})
    public void getPostsParsesJsonArrayIntoTypedList() {
        Response response = api.get("/posts");
        Assert.assertEquals(response.statusCode(), 200);
        JsonSchemaValidator.validate(response, "schemas/posts/post-list-response.schema.json");

        List<PostResponse> posts = JsonResponseParser.parse(
                response, new TypeReference<List<PostResponse>>() {});
        Assert.assertFalse(posts.isEmpty());
        Assert.assertEquals(posts.get(0).id(), 1);
    }

    @Test(groups = {"api", "regression"})
    public void dynamicJsonCanBeReadUsingJacksonTree() {
        Response response = api.get("/posts/1");
        JsonNode json = JsonResponseParser.parseTree(response);

        Assert.assertEquals(json.path("id").asInt(), 1);
        Assert.assertTrue(json.path("title").isTextual());
    }

    @Test(groups = {"api", "regression"})
    public void schemaValidationDetectsMissingRequiredFieldAndWrongType() {
        String invalidPayload = "{\"userId\":\"not-a-number\",\"id\":1,\"title\":\"Example\"}";
        AssertionError error = Assert.expectThrows(AssertionError.class,
                () -> JsonSchemaValidator.validateJson(
                        invalidPayload, "schemas/posts/post-response.schema.json"));
        Assert.assertTrue(error.getMessage().contains("contract validation failed"));
    }
}
