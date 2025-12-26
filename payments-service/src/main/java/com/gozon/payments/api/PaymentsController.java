package com.gozon.payments.api;

import com.gozon.payments.api.dto.BalanceResponse;
import com.gozon.payments.api.dto.CreateAccountResponse;
import com.gozon.payments.api.dto.TopUpRequest;
import com.gozon.payments.service.PaymentsService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
public class PaymentsController {
    private final PaymentsService paymentsService;

    public PaymentsController(PaymentsService paymentsService) {
        this.paymentsService = paymentsService;
    }

    @PostMapping("/accounts")
    public ResponseEntity<CreateAccountResponse> createAccount(@RequestHeader("X-User-Id") String userId) {
        var acc = paymentsService.createAccount(userId);
        return ResponseEntity.ok(new CreateAccountResponse(acc.getUserId(), acc.getBalance()));
    }

    @PostMapping("/accounts/topup")
    public ResponseEntity<BalanceResponse> topUp(@RequestHeader("X-User-Id") String userId, @Valid @RequestBody TopUpRequest req) {
        var acc = paymentsService.topUp(userId, req.getAmount());
        return ResponseEntity.ok(new BalanceResponse(acc.getUserId(), acc.getBalance()));
    }

    @GetMapping("/accounts/balance")
    public ResponseEntity<BalanceResponse> balance(@RequestHeader("X-User-Id") String userId) {
        var acc = paymentsService.getAccount(userId);
        if (acc == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(new BalanceResponse(acc.getUserId(), acc.getBalance()));
    }
}
