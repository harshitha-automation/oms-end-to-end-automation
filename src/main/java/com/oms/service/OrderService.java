
package com.oms.service;

import com.oms.entity.Order;
import com.oms.event.OrderEvent;
import com.oms.repository.OrderRepository;
import com.oms.repository.PaymentRepository;
import com.oms.repository.OrderEventRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final OrderEventRepository orderEventRepository;

    public OrderService(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            OrderEventRepository orderEventRepository) {

        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.orderEventRepository = orderEventRepository;
    }

    // Create a new order.
    public Order createOrder(
            Long productId, int quantity, double productPrice) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        // Validate the product available in our mock catalog.
        if (productId == null || productId != 1001L) {
            throw new EntityNotFoundException("Product not found");
        }

        if (productPrice <= 0 || !Double.isFinite(productPrice)) {
            throw new IllegalArgumentException(
                    "Product price must be greater than zero");
        }

        Order order = new Order();

        order.setProductId(productId);
        order.setQuantity(quantity);
        order.setTotalAmount(productPrice * quantity);
        order.setStatus("CREATED");

        return orderRepository.save(order);
    }

    // Retrieve an order.
    public Optional<Order> getOrder(Long id) {
        return orderRepository.findById(id);
    }

    // Confirm an order only after successful payment.
    @Transactional(noRollbackFor = IllegalStateException.class)
    public Order confirmOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Order not found"));

        boolean paymentSuccessful =
                paymentRepository.existsByOrderIdAndStatus(
                        orderId, "SUCCESS");

        // Reject confirmation if payment was unsuccessful.
        if (!paymentSuccessful) {

            OrderEvent event = new OrderEvent();

            event.setOrderId(orderId);
            event.setEventType("CONFIRMATION_REJECTED");
            event.setDescription(
                    "Order confirmation rejected because payment was unsuccessful");
            event.setCreatedAt(LocalDateTime.now());

            orderEventRepository.save(event);

            throw new IllegalStateException(
                    "Order cannot be confirmed without successful payment");
        }

        // Update order status.
        order.setStatus("CONFIRMED");

        Order confirmedOrder = orderRepository.save(order);

        // Record successful confirmation.
        OrderEvent event = new OrderEvent();

        event.setOrderId(orderId);
        event.setEventType("ORDER_CONFIRMED");
        event.setDescription(
                "Order successfully confirmed after payment");
        event.setCreatedAt(LocalDateTime.now());

        orderEventRepository.save(event);

        return confirmedOrder;
    }
}
