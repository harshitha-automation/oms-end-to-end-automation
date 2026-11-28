package com.oms.clients;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class ProductClient {

    private final RequestSpecification requestSpec;

    public ProductClient(RequestSpecification requestSpec) {
        this.requestSpec = requestSpec;
    }

    public Response getProduct(int productId) {

        return given()
                .spec(requestSpec)
                .when()
                .get("/products/" + productId);
    }
}