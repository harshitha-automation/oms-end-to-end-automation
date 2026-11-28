package com.oms.tests;

import com.oms.base.BaseTest;
import com.oms.clients.AuthClient;
import com.oms.clients.OrderClient;
import com.oms.utils.OrderTestHelper;

import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class OrderE2ETest extends BaseTest {

    private AuthClient authClient;
    private OrderClient orderClient;
    private OrderTestHelper helper;

    @BeforeClass
    public void initialize() {
        authClient = new AuthClient(requestSpec);
        orderClient = new OrderClient(requestSpec);
        helper = new OrderTestHelper(requestSpec);
    }

    // ================= AUTHENTICATION =================

    @Test(priority = 1, description = "Verify login with valid credentials")
    public void TC01_validLogin() {
        Response response = authClient.login("admin", "password123");

        assertEquals(response.statusCode(), 200);
        assertNotNull(response.jsonPath().getString("token"));
        assertFalse(response.jsonPath().getString("token").isEmpty());
    }

    @Test(priority = 2, description = "Verify login with invalid password")
    public void TC02_invalidPassword() {
        Response response = authClient.login("admin", "wrongpassword");

        assertEquals(response.statusCode(), 401);
    }

    @Test(priority = 3, description = "Verify login with invalid username")
    public void TC03_invalidUsername() {
        Response response = authClient.login("wronguser", "password123");

        assertEquals(response.statusCode(), 401);
    }

    @Test(priority = 4, description = "Verify login with empty credentials")
    public void TC04_emptyCredentials() {
        Response response = authClient.login("", "");

        helper.assertClientError(response);
    }

    // ================= PRODUCT =================

    @Test(priority = 5, description = "Verify valid product details")
    public void TC05_getValidProduct() {
        Response response = helper.getProduct("1001");

        assertEquals(response.statusCode(), 200);
        assertEquals(response.jsonPath().getInt("productId"), 1001);
        assertEquals(response.jsonPath().getString("productName"),
                "Test Product");
        assertEquals(response.jsonPath().getDouble("price"), 1000.0, 0.001);
        assertTrue(response.jsonPath().getInt("availableStock") > 0);
    }

    @Test(priority = 6, description = "Verify non-existing product returns 404")
    public void TC06_getInvalidProduct() {
        Response response = helper.getProduct("999999");

        assertEquals(response.statusCode(), 404);
    }

    @Test(priority = 7, description = "Verify invalid product ID format")
    public void TC07_invalidProductId() {
        Response response = helper.getProduct("not-a-number");

        helper.assertClientError(response);
    }

    // ================= ORDER =================

    @Test(priority = 8, description = "Verify successful order creation")
    public void TC08_createOrder() {
        Response response = orderClient.createOrder(1001, 2, 1000.0);

        assertEquals(response.statusCode(), 201);
        assertEquals(response.jsonPath().getInt("productId"), 1001);
        assertEquals(response.jsonPath().getInt("quantity"), 2);
        assertEquals(response.jsonPath().getDouble("totalAmount"), 2000.0);
        assertEquals(response.jsonPath().getString("status"), "CREATED");
    }

    @Test(priority = 9, description = "Verify order rejects zero quantity")
    public void TC09_zeroQuantity() {
        Response response = orderClient.createOrder(1001, 0, 1000.0);

        helper.assertClientError(response);
    }

    @Test(priority = 10, description = "Verify order rejects negative quantity")
    public void TC10_negativeQuantity() {
        Response response = orderClient.createOrder(1001, -2, 1000.0);

        helper.assertClientError(response);
    }

    @Test(priority = 11, description = "Verify order rejects invalid product")
    public void TC11_invalidProduct() {
        Response response = orderClient.createOrder(999999, 1, 1000.0);

        helper.assertClientError(response);
    }

    @Test(priority = 12, description = "Verify order total calculation")
    public void TC12_validateOrderAmount() {
        Response response = orderClient.createOrder(1001, 3, 1000.0);

        assertEquals(response.statusCode(), 201);
        assertEquals(response.jsonPath().getDouble("totalAmount"),
                3000.0, 0.001);
    }

    @Test(priority = 13, description = "Verify retrieval of existing order")
    public void TC13_getExistingOrder() {
        int orderId = helper.createOrder(2);

        Response response = orderClient.getOrder(orderId);

        assertEquals(response.statusCode(), 200);
        assertEquals(response.jsonPath().getInt("id"), orderId);
        assertEquals(response.jsonPath().getString("status"), "CREATED");
    }

    @Test(priority = 14, description = "Verify non-existing order returns 404")
    public void TC14_getInvalidOrder() {
        Response response = orderClient.getOrder(Integer.MAX_VALUE);

        assertEquals(response.statusCode(), 404);
    }

    // ================= PAYMENT =================

    @Test(priority = 15, description = "Verify successful payment")
    public void TC15_successfulPayment() {
        int orderId = helper.createOrder(2);

        Response response = helper.makePayment(orderId, 2000.0, false);

        assertEquals(response.statusCode(), 201);
        assertEquals(response.jsonPath().getString("status"), "SUCCESS");
        assertEquals(response.jsonPath().getInt("orderId"), orderId);
        assertNotNull(response.jsonPath().getString("transactionId"));
    }

    @Test(priority = 16, description = "Verify failed payment simulation")
    public void TC16_failedPayment() {
        int orderId = helper.createOrder(1);

        Response response = helper.makePayment(orderId, 1000.0, true);

        assertEquals(response.statusCode(), 201);
        assertEquals(response.jsonPath().getString("status"), "FAILED");
        assertEquals(response.jsonPath().getInt("orderId"), orderId);
    }

    @Test(priority = 17, description = "Verify payment rejects incorrect amount")
    public void TC17_incorrectPaymentAmount() {
        int orderId = helper.createOrder(2);

        Response response = helper.makePayment(orderId, 500.0, false);

        helper.assertClientError(response);
    }

    @Test(priority = 18, description = "Verify payment rejects invalid order")
    public void TC18_paymentForInvalidOrder() {
        Response response = helper.makePayment(
                Integer.MAX_VALUE, 1000.0, false);

        helper.assertClientError(response);
    }

    // ================= END-TO-END =================

    @Test(priority = 19, description = "Verify successful payment, confirmation and DB consistency")
    public void TC19_successfulEndToEndFlow() throws Exception {
        int orderId = helper.createOrder(2);

        Response payment = helper.makePayment(orderId, 2000.0, false);
        assertEquals(payment.statusCode(), 201);
        assertEquals(payment.jsonPath().getString("status"), "SUCCESS");

        Response confirmation = orderClient.confirmOrder(orderId);
        assertEquals(confirmation.statusCode(), 200);

        Response order = orderClient.getOrder(orderId);
        assertEquals(order.jsonPath().getString("status"), "CONFIRMED");

        helper.assertOrderInDatabase(orderId, 2, 2000.0, "CONFIRMED");
        helper.assertPaymentInDatabase(orderId, 2000.0, "SUCCESS");
        assertTrue(helper.eventExists(orderId, "ORDER_CONFIRMED"));
    }

    @Test(priority = 20, description = "Verify failed payment prevents confirmation and maintains DB consistency")
    public void TC20_failedPaymentEndToEndFlow() throws Exception {
        int orderId = helper.createOrder(1);

        Response payment = helper.makePayment(orderId, 1000.0, true);
        assertEquals(payment.statusCode(), 201);
        assertEquals(payment.jsonPath().getString("status"), "FAILED");

        Response confirmation = orderClient.confirmOrder(orderId);
        assertEquals(confirmation.statusCode(), 409);

        Response order = orderClient.getOrder(orderId);
        assertEquals(order.jsonPath().getString("status"), "CREATED");

        helper.assertOrderInDatabase(orderId, 1, 1000.0, "CREATED");
        helper.assertPaymentInDatabase(orderId, 1000.0, "FAILED");
        assertFalse(helper.paymentExists(orderId, "SUCCESS"));
        assertTrue(helper.eventExists(orderId, "CONFIRMATION_REJECTED"));
    }
}
