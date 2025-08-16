package com.pv.expense.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.pv.expense.model.Account;
import com.pv.expense.service.AccountService;
import com.pv.expense.util.Sessions;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/my-account")
public class MyAccountController {

    private final AccountService accounts;

    public MyAccountController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping
    public String form(HttpSession session, Model model) {
        var user = Sessions.getUser(session);
        if (user == null)
            return "redirect:/login";
        model.addAttribute("pageTitle", "Moj nalog");
        model.addAttribute("form", user);
        return "my-account";
    }

    @PostMapping
    public String update(@ModelAttribute("form") Account form,
            org.springframework.validation.BindingResult errors,
            jakarta.servlet.http.HttpSession session,
            org.springframework.ui.Model model) {
        var user = com.pv.expense.util.Sessions.getUser(session);
        if (user == null)
            return "redirect:/login";

        // Enforce identity from session
        form.setId(user.getId());
        form.setEmail(user.getEmail());
        form.setRole(user.getRole());

        // Manual validation (match React flow)
        if (form.getName() == null || form.getName().isBlank()) {
            errors.rejectValue("name", "required", "Ime je obavezno.");
        }
        // Password is OPTIONAL; keep old if blank
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            form.setPassword(user.getPassword());
        }

        if (errors.hasErrors()) {
            model.addAttribute("pageTitle", "Moj nalog");
            model.addAttribute("form", form);
            return "my-account";
        }

        try {
            var updated = accounts.update(form);
            com.pv.expense.util.Sessions.setUser(session, updated);
            model.addAttribute("pageTitle", "Moj nalog");
            model.addAttribute("form", updated);
            model.addAttribute("success", "Nalog je uspešno ažuriran!");
            return "my-account";
        } catch (IllegalArgumentException ex) {
            errors.reject("updateError", ex.getMessage());
            model.addAttribute("pageTitle", "Moj nalog");
            return "my-account";
        }
    }

}
