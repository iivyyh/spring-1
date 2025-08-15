package com.pv.expense.storage;

import com.pv.expense.model.Account;
import com.pv.expense.model.Role;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryStore {

  private final Map<String, Account> accounts = new ConcurrentHashMap<>();

  public InMemoryStore() {
    // seed initial data
    save(new Account(genId(), "admin@example.com", "Admin", "admin123", Role.Admin));
    save(new Account(genId(), "ivona@example.com", "Ivona", "ivona123", Role.User));
  }

  private String genId() {
    return UUID.randomUUID().toString().substring(0, 8);
  }

  public List<Account> findAllAccounts() {
    return new ArrayList<>(accounts.values());
  }

  public Optional<Account> findAccount(String id) {
    return Optional.ofNullable(accounts.get(id));
  }

  public Account save(Account a) {
    if (a.getId() == null || a.getId().isBlank()) {
      a.setId(genId());
    }
    accounts.put(a.getId(), a);
    return a;
  }

  public void deleteAccount(String id) {
    accounts.remove(id);
  }

  public boolean emailExists(String email, String ignoreId) {
    return accounts.values().stream()
      .anyMatch(a -> a.getEmail().equalsIgnoreCase(email)
        && (ignoreId == null || !ignoreId.equals(a.getId())));
  }

  public Optional<Account> findByEmail(String email) {
  return accounts.values().stream()
      .filter(a -> a.getEmail().equalsIgnoreCase(email))
      .findFirst();
}

public Optional<Account> findByEmailAndPassword(String email, String password) {
  return accounts.values().stream()
      .filter(a -> a.getEmail().equalsIgnoreCase(email) && a.getPassword().equals(password))
      .findFirst();
}

public Account update(Account updated) {
  if (updated.getId() == null || !accounts.containsKey(updated.getId())) {
    throw new IllegalArgumentException("Nalog ne postoji.");
  }
  accounts.put(updated.getId(), updated);
  return updated;
}

public boolean existsOtherWithEmail(String email, String excludeId) {
  return accounts.values().stream()
      .anyMatch(a -> a.getEmail().equalsIgnoreCase(email) && !a.getId().equals(excludeId));
}

}
