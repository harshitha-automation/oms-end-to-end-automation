
package com.oms.controller;

import com.oms.entity.Payment;
import com.oms.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<Payment> processPayment(
            @RequestBody Map<String, Object> request) {

        Long orderId = Long.valueOf(
                request.get("orderId").toString());

        double amount = Double.parseDouble(
                request.get("amount").toString());

        boolean simulateFailure = Boolean.parseBoolean(
                request.get("simulateFailure").toString());

        Payment payment = paymentService.processPayment(
                orderId, amount, simulateFailure);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(payment);
    }
}
