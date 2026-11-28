package com.oms.clients;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class PaymentClient {

    private final RequestSpecification requestSpec;

    public PaymentClient(RequestSpecification requestSpec) {
        this.requestSpec = requestSpec;
    }

    public Response processPayment(
            int orderId,
            double amount,
            boolean simulateFailure) {

        Map<String, Object> requestBody = Map.of(
                "orderId", orderId,
                "amount", amount,
                "simulateFailure", simulateFailure
        );

        return given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/payments");
    }
}
