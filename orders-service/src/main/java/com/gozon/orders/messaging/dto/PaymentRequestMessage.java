package com.gozon.orders.messaging.dto;

import java.util.UUID;

public class PaymentRequestMessage {
    private UUID orderId;
    private String userId;
    private long amount;
    private String description;

    public PaymentRequestMessage() {}

    public PaymentRequestMessage(UUID orderId, String userId, long amount, String description) {
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.description = description;
    }

    public UUID getOrderId() { return orderId; }
    public void setOrderId(UUID orderId) { this.orderId = orderId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
