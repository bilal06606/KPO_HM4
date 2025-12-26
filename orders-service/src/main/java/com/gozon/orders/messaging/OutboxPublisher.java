package com.gozon.orders.messaging;

import com.gozon.orders.domain.OutboxMessage;
import com.gozon.orders.repo.OutboxRepository;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Component
public class OutboxPublisher {
    private final OutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    public OutboxPublisher(OutboxRepository outboxRepository, RabbitTemplate rabbitTemplate) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelayString = "${outbox.publish-interval-ms:300}")
    public void tick() {
        publishOne();
    }

    @Transactional
    public void publishOne() {
        OutboxMessage msg = outboxRepository.lockNextPending().orElse(null);
        if (msg == null) return;

        MessageProperties props = new MessageProperties();
        props.setContentType("application/json");
        props.setMessageId(msg.getMessageId().toString());
        props.setHeader("event_type", msg.getType());
        Message amqp = new Message(msg.getPayload().getBytes(StandardCharsets.UTF_8), props);

        rabbitTemplate.send("", "payments.request", amqp);

        msg.markSent(Instant.now());
        outboxRepository.save(msg);
    }
}
