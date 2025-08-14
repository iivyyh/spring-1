package com.pv.expense.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.pv.expense.model.Transaction;
import com.pv.expense.store.AppStore;

@Service
public class TransactionService {
    private final AppStore store;

    public TransactionService(AppStore store) {
        this.store = store;
    }

    public List<Transaction> forAccount(String accountId) {
        return store.findTransactionsByAccount(accountId);
    }

    public Optional<Transaction> find(String id) {
        return store.findTransaction(id);
    }

    public Transaction update(Transaction t) {
        return store.updateTransaction(t);
    }

    public void delete(String id) {
        store.deleteTransaction(id);
    }

    public Transaction create(String accountId, String text,
            BigDecimal amount, String categoryId) {
        return store.createTransaction(accountId, text, amount, categoryId);
    }

    public Transaction create(String accountId, String text,
            BigDecimal amount, String categoryId,
            List<String> tagIds) {
                System.out.println("TX tags -> " + tagIds); // should print [hrana, prevoz]
        return store.createTransaction(accountId, text, amount, categoryId, tagIds);
    }
}
