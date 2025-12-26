package com.gozon.orders.messaging.dto;

import java.util.UUID;

public class PaymentResultMessage {
    private UUID orderId;
    private String userId;
    private String status;
    private String reason;

    public UUID getOrderId() { return orderId; }
    public void setOrderId(UUID orderId) { this.orderId = orderId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
