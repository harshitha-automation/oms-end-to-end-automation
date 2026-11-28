package com.oms.clients;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class OrderClient {

    private final RequestSpecification requestSpec;

    public OrderClient(RequestSpecification requestSpec) {
        this.requestSpec = requestSpec;
    }

    public Response createOrder(int productId, int quantity, double productPrice) {

        Map<String, Object> requestBody = Map.of(
                "productId", productId,
                "quantity", quantity,
                "productPrice", productPrice
        );

        return given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/orders");
    }

    public Response getOrder(int orderId) {

        return given()
                .spec(requestSpec)
                .when()
                .get("/orders/" + orderId);
    }

    public Response confirmOrder(int orderId) {

        return given()
                .spec(requestSpec)
                .when()
                .post("/orders/" + orderId + "/confirm");
    }
}
