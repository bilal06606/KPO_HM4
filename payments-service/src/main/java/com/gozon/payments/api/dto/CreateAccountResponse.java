package com.gozon.payments.api.dto;

public class CreateAccountResponse {
    private String userId;
    private long balance;

    public CreateAccountResponse(String userId, long balance) {
        this.userId = userId;
        this.balance = balance;
    }

    public String getUserId() { return userId; }
    public long getBalance() { return balance; }
}
