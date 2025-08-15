package com.pv.expense.util;

import com.pv.expense.model.Account;
import com.pv.expense.model.Role;

import jakarta.servlet.http.HttpSession;

public final class Sessions {
  private Sessions() {}
  public static final String CURRENT_USER = "currentUser";

  public static Account getUser(HttpSession session) {
    return (Account) session.getAttribute(CURRENT_USER);
  }

  public static void setUser(HttpSession session, Account acc) {
    session.setAttribute(CURRENT_USER, acc);
  }

  public static void clear(HttpSession session) {
    session.invalidate();
  }

  public static boolean isLogged(HttpSession session) {
    return getUser(session) != null;
  }

  public static boolean isAdmin(HttpSession session) {
    Account u = getUser(session);
    return u != null && u.getRole() == Role.Admin;
  }
}
