package com.gozon.orders.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gozon.orders.domain.OrderEntity;
import com.gozon.orders.domain.OrderStatus;
import com.gozon.orders.domain.OutboxMessage;
import com.gozon.orders.messaging.dto.PaymentRequestMessage;
import com.gozon.orders.repo.OrderRepository;
import com.gozon.orders.repo.OutboxRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OrderService(OrderRepository orderRepository, OutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public OrderEntity createOrder(String userId, long amount, String description) {
        UUID orderId = UUID.randomUUID();
        OrderEntity order = new OrderEntity(orderId, userId, amount, description, OrderStatus.NEW, Instant.now());
        orderRepository.save(order);

        if (!outboxRepository.existsByAggregateIdAndType(orderId, "PAYMENT_REQUEST")) {
            UUID messageId = UUID.randomUUID();
            PaymentRequestMessage msg = new PaymentRequestMessage(orderId, userId, amount, description);
            String payload;
            try {
                payload = objectMapper.writeValueAsString(msg);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
            OutboxMessage outbox = new OutboxMessage(UUID.randomUUID(), messageId, orderId, "PAYMENT_REQUEST", payload, "PENDING", Instant.now());
            outboxRepository.save(outbox);
        }
        return order;
    }

    public List<OrderEntity> listOrders(String userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Optional<OrderEntity> getOrder(UUID id) {
        return orderRepository.findById(id);
    }

    @Transactional
    public void applyPaymentResult(UUID orderId, String resultStatus) {
        OrderEntity order = orderRepository.findById(orderId).orElse(null);
        if (order == null) return;
        if (order.getStatus() == OrderStatus.FINISHED || order.getStatus() == OrderStatus.CANCELLED) return;
        if ("SUCCESS".equals(resultStatus)) {
            order.setStatus(OrderStatus.FINISHED);
        } else {
            order.setStatus(OrderStatus.CANCELLED);
        }
        orderRepository.save(order);
    }
}
