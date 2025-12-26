package com.gozon.orders.api.dto;

import com.gozon.orders.domain.OrderEntity;
import java.time.Instant;
import java.util.UUID;

public class OrderResponse {
    private UUID id;
    private String userId;
    private long amount;
    private String description;
    private String status;
    private Instant createdAt;

    public static OrderResponse from(OrderEntity e) {
        OrderResponse r = new OrderResponse();
        r.id = e.getId();
        r.userId = e.getUserId();
        r.amount = e.getAmount();
        r.description = e.getDescription();
        r.status = e.getStatus().name();
        r.createdAt = e.getCreatedAt();
        return r;
    }

    public UUID getId() { return id; }
    public String getUserId() { return userId; }
    public long getAmount() { return amount; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
