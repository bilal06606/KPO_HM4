package com.gozon.orders.api;

import com.gozon.orders.api.dto.CreateOrderRequest;
import com.gozon.orders.api.dto.OrderResponse;
import com.gozon.orders.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrdersController {
    private final OrderService orderService;

    public OrdersController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@RequestHeader("X-User-Id") String userId, @Valid @RequestBody CreateOrderRequest req) {
        return ResponseEntity.ok(OrderResponse.from(orderService.createOrder(userId, req.getAmount(), req.getDescription())));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> list(@RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(orderService.listOrders(userId).stream().map(OrderResponse::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> get(@RequestHeader("X-User-Id") String userId, @PathVariable UUID id) {
        var order = orderService.getOrder(id).orElse(null);
        if (order == null) return ResponseEntity.notFound().build();
        if (!order.getUserId().equals(userId)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(OrderResponse.from(order));
    }
}
