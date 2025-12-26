package com.gozon.orders.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gozon.orders.messaging.dto.PaymentResultMessage;
import com.gozon.orders.service.OrderService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentResultConsumer {
    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    public PaymentResultConsumer(ObjectMapper objectMapper, OrderService orderService) {
        this.objectMapper = objectMapper;
        this.orderService = orderService;
    }

    @RabbitListener(queues = "payments.result")
    public void onMessage(byte[] body) {
        try {
            PaymentResultMessage msg = objectMapper.readValue(body, PaymentResultMessage.class);
            orderService.applyPaymentResult(msg.getOrderId(), msg.getStatus());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
