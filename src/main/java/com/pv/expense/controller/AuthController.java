package com.pv.expense.controller;

import com.pv.expense.model.Account;
import com.pv.expense.service.AccountService;
import com.pv.expense.util.Sessions;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

  private final AccountService accounts;

  public AuthController(AccountService accounts) {
    this.accounts = accounts;
  }

  // Register
  @GetMapping("/register")
  public String registerForm(Model model) {
    model.addAttribute("pageTitle", "Registracija");
    model.addAttribute("form", new Account());
    return "register";
  }

  @PostMapping("/register")
  public String register(@Valid @ModelAttribute("form") Account form,
                         BindingResult errors,
                         Model model) {
    if (errors.hasErrors()) {
      model.addAttribute("pageTitle", "Registracija");
      return "register";
    }
    try {
      accounts.register(form);
      return "redirect:/login";
    } catch (IllegalArgumentException ex) {
      errors.rejectValue("email", "duplicate", ex.getMessage());
      model.addAttribute("pageTitle", "Registracija");
      return "register";
    }
  }

  // Login
  @GetMapping("/login")
  public String loginForm(Model model) {
    model.addAttribute("pageTitle", "Prijava");
    return "login";
  }

  @PostMapping("/login")
  public String login(@RequestParam String email,
                      @RequestParam String password,
                      HttpSession session,
                      Model model) {
    return accounts.login(email, password)
        .map(u -> {
          Sessions.setUser(session, u);
          // React app navigates to home; we will decide view routing by role in header + guards
          return "redirect:/";
        })
        .orElseGet(() -> {
          model.addAttribute("pageTitle", "Prijava");
          model.addAttribute("error", "Neispravan email i/ili lozinka.");
          return "login";
        });
  }

  // Logout
  @GetMapping("/logout")
  public String logout(HttpSession session) {
    Sessions.clear(session);
    return "redirect:/";
  }
}
