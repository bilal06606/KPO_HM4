package com.gozon.payments.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(nullable = false)
    private long balance;

    protected Account() {}

    public Account(String userId, long balance) {
        this.userId = userId;
        this.balance = balance;
    }

    public String getUserId() { return userId; }
    public long getBalance() { return balance; }

    public void setBalance(long balance) { this.balance = balance; }
}
