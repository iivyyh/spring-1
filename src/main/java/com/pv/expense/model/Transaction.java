package com.pv.expense.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Transaction {
    private String id;
    private String accountId; // owner (current user)
    private String text; // description
    private BigDecimal amount; // +income / -expense
    private String categoryId; // FK to Category
    private LocalDateTime createdAt;

    // add field
private List<String> tagIds = new ArrayList<>();

// getters/setters
public List<String> getTagIds() { return tagIds; }
public void setTagIds(List<String> tagIds) {
    this.tagIds = (tagIds == null) ? new ArrayList<>() : new ArrayList<>(tagIds);
}

    public Transaction() {
    }

    public Transaction(String id, String accountId, String text, BigDecimal amount, String categoryId,
            LocalDateTime createdAt, List<String> tagIds) {
        this.id = id;
        this.accountId = accountId;
        this.text = text;
        this.amount = amount;
        this.categoryId = categoryId;
        this.createdAt = createdAt;
        this.tagIds = tagIds;
    }

    // getters/setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
