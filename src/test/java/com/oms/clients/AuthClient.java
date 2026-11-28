package com.oms.clients;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class AuthClient {

    private final RequestSpecification requestSpec;

    public AuthClient(RequestSpecification requestSpec) {
        this.requestSpec = requestSpec;
    }

    public Response login(String username, String password) {

        Map<String, String> requestBody = Map.of(
                "username", username,
                "password", password
        );

        return given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/auth/login");
    }
}