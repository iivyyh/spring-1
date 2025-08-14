package com.pv.expense.service;

import com.pv.expense.model.Account;
import com.pv.expense.model.Role;
import com.pv.expense.storage.InMemoryStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AccountService {
  private final InMemoryStore store;

  public AccountService(InMemoryStore store) {
    this.store = store;
  }

  public List<Account> list() {
    return store.findAllAccounts();
  }

  public Account create(Account a) {
    if (a.getRole() == null) a.setRole(Role.User);
    if (store.emailExists(a.getEmail(), null)) {
      throw new IllegalArgumentException("Nalog sa ovom email adresom već postoji.");
    }
    return store.save(a);
  }

  public Account register(Account a) {
    if (a.getRole() == null) a.setRole(Role.User);
    if (store.emailExists(a.getEmail(), null)) {
      throw new IllegalArgumentException("Nalog sa ovom email adresom već postoji.");
    }
    return store.save(a);
  }

  public Optional<Account> login(String email, String password) {
    return store.findByEmailAndPassword(email, password);
  }

  public Account update(Account a) {
    if (store.existsOtherWithEmail(a.getEmail(), a.getId())) {
      throw new IllegalArgumentException("Nalog sa ovom email adresom već postoji.");
    }
    if (a.getRole() == null) a.setRole(Role.User);
    return store.update(a);
  }

  public void delete(String id) {
    store.deleteAccount(id);
  }

  public Optional<Account> findByEmail(String email) {
    return store.findByEmail(email);
  }

  public Optional<Account> findById(String id) {
  return store.findAccount(id);
}
}
