package com.gozon.payments.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inbox")
public class InboxMessage {
    @Id
    @Column(name = "message_id", columnDefinition = "uuid")
    private UUID messageId;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    protected InboxMessage() {}

    public InboxMessage(UUID messageId, Instant receivedAt) {
        this.messageId = messageId;
        this.receivedAt = receivedAt;
    }

    public UUID getMessageId() { return messageId; }
    public Instant getReceivedAt() { return receivedAt; }
}
