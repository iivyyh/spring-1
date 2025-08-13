package com.pv.expense.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class Account {
  private String id;

  @Email @NotBlank
  private String email;

  @NotBlank
  private String name;

  //@NotBlank
  private String password;

  private Role role = Role.User;

  public Account() {}

  public Account(String id, String email, String name, String password, Role role) {
    this.id = id;
    this.email = email;
    this.name = name;
    this.password = password;
    this.role = role == null ? Role.User : role;
  }

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }

  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }

  public String getName() { return name; }
  public void setName(String name) { this.name = name; }

  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }

  public Role getRole() { return role; }
  public void setRole(Role role) { this.role = role; }
}
