
package com.oms.service;

import com.oms.entity.Order;
import com.oms.entity.Payment;
import com.oms.repository.OrderRepository;
import com.oms.repository.PaymentRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    // Process payment for an existing order.
    public Payment processPayment(
            Long orderId, double amount, boolean simulateFailure) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Order not found"));

        // Validate payment amount.
        if (!Double.isFinite(amount)
                || amount != order.getTotalAmount()) {

            throw new IllegalArgumentException(
                    "Payment amount does not match order amount");
        }

        Payment payment = new Payment();

        payment.setOrderId(orderId);
        payment.setAmount(amount);

        if (simulateFailure) {
            payment.setStatus("FAILED");
        } else {
            payment.setStatus("SUCCESS");
        }

        payment.setTransactionId("TXN-" + UUID.randomUUID());

        return paymentRepository.save(payment);
    }
}
