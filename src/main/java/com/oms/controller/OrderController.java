
package com.oms.controller;

import com.oms.entity.Order;
import com.oms.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Create a new order.
    @PostMapping
    public ResponseEntity<Order> createOrder(
            @RequestBody Map<String, Object> request) {

        Long productId = Long.valueOf(
                request.get("productId").toString());

        int quantity = Integer.parseInt(
                request.get("quantity").toString());

        double productPrice = Double.parseDouble(
                request.get("productPrice").toString());

        Order order = orderService.createOrder(
                productId, quantity, productPrice);

        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    // Retrieve an existing order.
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return orderService.getOrder(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Confirm an order after successful payment.
    @PostMapping("/{id}/confirm")
    public ResponseEntity<?> confirmOrder(@PathVariable Long id) {

        try {
            Order confirmedOrder = orderService.confirmOrder(id);
            return ResponseEntity.ok(confirmedOrder);

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
