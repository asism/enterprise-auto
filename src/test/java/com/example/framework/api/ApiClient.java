package com.example.framework.api;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ApiClient {
    public Response get(String path) {
        return given().spec(ApiSpecFactory.baseSpec()).when().get(path);
    }

    public Response get(String path, String token) {
        return given().spec(ApiSpecFactory.authenticated(token)).when().get(path);
    }

    /** Uses the authenticated session associated with the current TestNG thread. */
    public Response getAuthenticated(String path) {
        return get(path, ApiSessionManager.accessToken());
    }

    public Response post(String path, Object body) {
        return given().spec(ApiSpecFactory.baseSpec()).body(body).when().post(path);
    }

    public Response post(String path, Object body, String token) {
        return given().spec(ApiSpecFactory.authenticated(token))
                .body(body).when().post(path);
    }

    public Response postAuthenticated(String path, Object body) {
        return post(path, body, ApiSessionManager.accessToken());
    }

    public Response delete(String path, String token) {
        return given().spec(ApiSpecFactory.authenticated(token)).when().delete(path);
    }

    public Response deleteAuthenticated(String path) {
        return delete(path, ApiSessionManager.accessToken());
    }
}
