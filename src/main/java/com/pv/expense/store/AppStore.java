package com.pv.expense.store;

import com.pv.expense.model.Category;
import com.pv.expense.model.Tag;
import com.pv.expense.model.Transaction;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory, app-scope storage. This replaces a database.
 */
@Component
public class AppStore {
    // master lists
    private final Map<String, Category> categories = new ConcurrentHashMap<>();
    private final Map<String, Transaction> transactions = new ConcurrentHashMap<>();
private final Map<String, Tag> tags = new ConcurrentHashMap<>();

    @PostConstruct
    public void seed() {
        // categories like in your React app
        addCategory(new Category("food", "Hrana"));
        addCategory(new Category("transport", "Prevoz"));
        addCategory(new Category("rent", "Stan"));
        addCategory(new Category("fun", "Zabava"));
        addCategory(new Category("other", "Ostalo"));

        // optional: no seed transactions (React starts empty for per-user)
    }

    // --- Categories ---
    public List<Category> getAllCategories() {
        return categories.values().stream()
                .sorted(Comparator.comparing(Category::getName))
                .collect(Collectors.toList());
    }
    public Category getCategory(String id) { return categories.get(id); }
    public void addCategory(Category c) { categories.put(c.getId(), c); }

    // --- Transactions ---
    public List<Transaction> findTransactionsByAccount(String accountId) {
        return transactions.values().stream()
                .filter(t -> Objects.equals(t.getAccountId(), accountId))
                .sorted(Comparator.comparing(Transaction::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public Optional<Transaction> findTransaction(String id) {
        return Optional.ofNullable(transactions.get(id));
    }

   public Transaction createTransaction(String accountId, String text,
                                    BigDecimal amount, String categoryId) {
    // keep backward-compat
    return createTransaction(accountId, text, amount, categoryId, List.of());
}

public Transaction createTransaction(String accountId, String text,
        BigDecimal amount, String categoryId, List<String> tagIds) {
    String id = UUID.randomUUID().toString();
    Transaction t = new Transaction(id, accountId, text, amount, categoryId, LocalDateTime.now(), tagIds == null ? List.of() : tagIds);
    transactions.put(id, t);
    return t;
}

public Transaction updateTransaction(Transaction updated) {
    transactions.put(updated.getId(), updated); // includes updated.getTagIds()
    return updated;
}

    public void deleteTransaction(String id) {
        transactions.remove(id);
    }

    public List<Tag> getAllTags() {
    return tags.values().stream()
            .sorted(Comparator.comparing(Tag::getName))
            .collect(Collectors.toList());
}
public Tag getTag(String id) { return tags.get(id); }

private String normalizeTag(String raw) {
    if (raw == null) return "";
    String s = raw.trim();
    if (s.startsWith("#")) s = s.substring(1);
    s = s.toLowerCase().replaceAll("[^a-z0-9_-]", "");
    return s;
}

public Tag getOrCreateTag(String raw) {
    String slug = normalizeTag(raw);
    if (slug.isBlank()) return null;
    return tags.computeIfAbsent(slug, k -> new Tag(k, k));
}

public List<Tag> getOrCreateAllTags(Collection<String> names) {
    if (names == null) return List.of();
    return names.stream()
            .map(this::getOrCreateTag)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
}


}
