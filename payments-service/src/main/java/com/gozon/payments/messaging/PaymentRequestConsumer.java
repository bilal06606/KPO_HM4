package com.gozon.payments.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gozon.payments.messaging.dto.PaymentRequestMessage;
import com.gozon.payments.service.PaymentsService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PaymentRequestConsumer {
    private final ObjectMapper objectMapper;
    private final PaymentsService paymentsService;

    public PaymentRequestConsumer(ObjectMapper objectMapper, PaymentsService paymentsService) {
        this.objectMapper = objectMapper;
        this.paymentsService = paymentsService;
    }

    @RabbitListener(queues = "payments.request")
    public void onMessage(Message message) {
        try {
            String messageIdStr = message.getMessageProperties().getMessageId();
            UUID messageId = messageIdStr == null ? UUID.randomUUID() : UUID.fromString(messageIdStr);
            PaymentRequestMessage req = objectMapper.readValue(message.getBody(), PaymentRequestMessage.class);
            paymentsService.handlePaymentRequest(messageId, req);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
