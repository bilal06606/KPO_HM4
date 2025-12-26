package com.gozon.payments.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gozon.payments.domain.*;
import com.gozon.payments.messaging.dto.PaymentRequestMessage;
import com.gozon.payments.messaging.dto.PaymentResultMessage;
import com.gozon.payments.repo.AccountRepository;
import com.gozon.payments.repo.InboxRepository;
import com.gozon.payments.repo.OutboxRepository;
import com.gozon.payments.repo.PaymentTransactionRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentsService {
    private final AccountRepository accountRepository;
    private final InboxRepository inboxRepository;
    private final PaymentTransactionRepository txRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public PaymentsService(AccountRepository accountRepository, InboxRepository inboxRepository, PaymentTransactionRepository txRepository, OutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.accountRepository = accountRepository;
        this.inboxRepository = inboxRepository;
        this.txRepository = txRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Account createAccount(String userId) {
        if (accountRepository.existsById(userId)) return accountRepository.findById(userId).orElseThrow();
        Account acc = new Account(userId, 0);
        return accountRepository.save(acc);
    }

    @Transactional
    public Account topUp(String userId, long amount) {
        Account acc = accountRepository.lockByUserId(userId).orElse(null);
        if (acc == null) throw new IllegalStateException("NO_ACCOUNT");
        acc.setBalance(acc.getBalance() + amount);
        return accountRepository.save(acc);
    }

    public Account getAccount(String userId) {
        return accountRepository.findById(userId).orElse(null);
    }

    @Transactional
    public void handlePaymentRequest(UUID messageId, PaymentRequestMessage req) {
        try {
            inboxRepository.save(new InboxMessage(messageId, Instant.now()));
        } catch (DataIntegrityViolationException e) {
            return;
        }

        PaymentTransaction existing = txRepository.findById(req.getOrderId()).orElse(null);
        if (existing != null) {
            ensureResultOutbox(existing.getOrderId(), existing.getUserId(), existing.getStatus(), null);
            return;
        }

        PaymentStatus status;
        String reason = null;

        Account acc = accountRepository.lockByUserId(req.getUserId()).orElse(null);
        if (acc == null) {
            status = PaymentStatus.NO_ACCOUNT;
            reason = "NO_ACCOUNT";
        } else if (acc.getBalance() < req.getAmount()) {
            status = PaymentStatus.INSUFFICIENT_FUNDS;
            reason = "INSUFFICIENT_FUNDS";
        } else {
            acc.setBalance(acc.getBalance() - req.getAmount());
            accountRepository.save(acc);
            status = PaymentStatus.SUCCESS;
        }

        txRepository.save(new PaymentTransaction(req.getOrderId(), req.getUserId(), req.getAmount(), status, Instant.now()));
        ensureResultOutbox(req.getOrderId(), req.getUserId(), status, reason);
    }

    private void ensureResultOutbox(UUID orderId, String userId, PaymentStatus status, String reason) {
        if (outboxRepository.existsByAggregateIdAndType(orderId, "PAYMENT_RESULT")) return;
        UUID outboxId = UUID.randomUUID();
        UUID outMsgId = UUID.randomUUID();
        PaymentResultMessage result = new PaymentResultMessage(orderId, userId, status == PaymentStatus.SUCCESS ? "SUCCESS" : "FAIL", reason);
        String payload;
        try {
            payload = objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        OutboxMessage outbox = new OutboxMessage(outboxId, outMsgId, orderId, "PAYMENT_RESULT", payload, "PENDING", Instant.now());
        outboxRepository.save(outbox);
    }
}
