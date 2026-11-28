
package com.oms.utils;

import com.oms.clients.OrderClient;
import com.oms.clients.PaymentClient;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.*;

public class OrderTestHelper {

    private static final int PRODUCT_ID = 1001;
    private static final double PRODUCT_PRICE = 1000.0;

    // Keep this URL identical to application.properties.
    private static final String DB_URL =
            "jdbc:h2:file:./data/omsdb;AUTO_SERVER=TRUE";

    private final RequestSpecification requestSpec;
    private final OrderClient orderClient;
    private final PaymentClient paymentClient;

    public OrderTestHelper(RequestSpecification requestSpec) {
        this.requestSpec = requestSpec;
        this.orderClient = new OrderClient(requestSpec);
        this.paymentClient = new PaymentClient(requestSpec);
    }

    // Gets product details.
    public Response getProduct(String productId) {
        return given()
                .spec(requestSpec)
                .when()
                .get("/products/" + productId);
    }

    // Creates an order and returns its ID.
    public int createOrder(int quantity) {
        Response response = orderClient.createOrder(
                PRODUCT_ID, quantity, PRODUCT_PRICE);

        assertEquals(response.statusCode(), 201);

        int orderId = response.jsonPath().getInt("id");
        assertTrue(orderId > 0);

        return orderId;
    }

    // Processes a payment.
    public Response makePayment(
            int orderId, double amount, boolean simulateFailure) {

        return paymentClient.processPayment(
                orderId, amount, simulateFailure);
    }

    // Checks whether the response is a 4xx client error.
    public void assertClientError(Response response) {
        assertTrue(
                response.statusCode() >= 400
                        && response.statusCode() < 500,
                "Expected 4xx but received: " + response.statusCode()
        );
    }

    // Opens a connection to the H2 database.
    private Connection getConnection() throws Exception {
        return DriverManager.getConnection(DB_URL, "sa", "");
    }

    // Validates order details in the database.
    public void assertOrderInDatabase(
            int orderId, int quantity, double amount, String status)
            throws Exception {

        String sql = "SELECT product_id, quantity, total_amount, status " +
                "FROM orders WHERE id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Order not found in database");

                assertEquals(rs.getInt("product_id"), PRODUCT_ID);
                assertEquals(rs.getInt("quantity"), quantity);
                assertEquals(rs.getDouble("total_amount"), amount, 0.001);
                assertEquals(rs.getString("status"), status);
            }
        }
    }

    // Validates payment details in the database.
    public void assertPaymentInDatabase(
            int orderId, double amount, String status) throws Exception {

        String sql = "SELECT amount, status, transaction_id " +
                "FROM payments WHERE order_id = ? AND status = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setString(2, status);

            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Payment not found in database");

                assertEquals(rs.getDouble("amount"), amount, 0.001);
                assertEquals(rs.getString("status"), status);
                assertNotNull(rs.getString("transaction_id"));
            }
        }
    }

    // Checks whether a payment with the given status exists.
    public boolean paymentExists(int orderId, String status)
            throws Exception {

        String sql = "SELECT COUNT(*) FROM payments " +
                "WHERE order_id = ? AND status = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setString(2, status);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Checks whether an order event exists.
    public boolean eventExists(int orderId, String eventType)
            throws Exception {

        String sql = "SELECT COUNT(*) FROM order_events " +
                "WHERE order_id = ? AND event_type = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setString(2, eventType);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}
