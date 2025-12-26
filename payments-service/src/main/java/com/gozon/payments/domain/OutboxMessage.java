package com.gozon.payments.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox", uniqueConstraints = {
        @UniqueConstraint(name = "uq_outbox_message_id", columnNames = {"message_id"}),
        @UniqueConstraint(name = "uq_outbox_aggregate_type", columnNames = {"aggregate_id","type"})
})
public class OutboxMessage {
    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "message_id", nullable = false, columnDefinition = "uuid")
    private UUID messageId;

    @Column(name = "aggregate_id", nullable = false, columnDefinition = "uuid")
    private UUID aggregateId;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false, columnDefinition = "text")
    private String payload;

    @Column(nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    protected OutboxMessage() {}

    public OutboxMessage(UUID id, UUID messageId, UUID aggregateId, String type, String payload, String status, Instant createdAt) {
        this.id = id;
        this.messageId = messageId;
        this.aggregateId = aggregateId;
        this.type = type;
        this.payload = payload;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public UUID getMessageId() { return messageId; }
    public UUID getAggregateId() { return aggregateId; }
    public String getType() { return type; }
    public String getPayload() { return payload; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getSentAt() { return sentAt; }

    public void markSent(Instant now) {
        this.status = "SENT";
        this.sentAt = now;
    }
}
