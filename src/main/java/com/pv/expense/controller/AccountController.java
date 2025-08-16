package com.pv.expense.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.pv.expense.model.Account;
import com.pv.expense.model.Role;
import com.pv.expense.service.AccountService;
import com.pv.expense.util.Sessions;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accounts;

    public AccountController(AccountService accounts) {
        this.accounts = accounts;
    }

    // LIST + empty form (create)
    @GetMapping
    public String list(Model model, HttpSession session) {
        if (!Sessions.isAdmin(session))
            return "redirect:/";
        model.addAttribute("pageTitle", "Nalozi");
        model.addAttribute("accounts", accounts.list());
        model.addAttribute("roles", Role.values());
        model.addAttribute("form", new Account());
        model.addAttribute("editMode", false);
        return "accounts";
    }

    // SELECT (load form with existing account)
    @GetMapping("/{id}")
    public String edit(@PathVariable String id, Model model, HttpSession session) {
        if (!Sessions.isAdmin(session))
            return "redirect:/";
        var acc = accounts.list().stream().filter(a -> a.getId().equals(id)).findFirst().orElse(null);
        if (acc == null)
            return "redirect:/accounts";
        model.addAttribute("pageTitle", "Nalozi");
        model.addAttribute("accounts", accounts.list());
        model.addAttribute("roles", Role.values());
        model.addAttribute("form", acc);
        model.addAttribute("editMode", true);
        return "accounts";
    }

    // CREATE
    @PostMapping
    public String create(@ModelAttribute("form") Account form,
            BindingResult errors,
            Model model,
            HttpSession session) {
        if (!Sessions.isAdmin(session))
            return "redirect:/";

        // manual validations for create
        if (form.getEmail() == null || form.getEmail().isBlank()) {
            errors.rejectValue("email", "required", "Email je obavezan.");
        }
        if (form.getName() == null || form.getName().isBlank()) {
            errors.rejectValue("name", "required", "Ime je obavezno.");
        }
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            errors.rejectValue("password", "required", "Lozinka je obavezna.");
        }

        if (errors.hasErrors()) {
            model.addAttribute("pageTitle", "Nalozi");
            model.addAttribute("accounts", accounts.list());
            model.addAttribute("roles", Role.values());
            model.addAttribute("editMode", false);
            return "accounts";
        }
        try {
            if (form.getRole() == null)
                form.setRole(Role.User);
            accounts.create(form);
            return "redirect:/accounts";
        } catch (IllegalArgumentException ex) {
            errors.rejectValue("email", "duplicate", ex.getMessage());
            model.addAttribute("pageTitle", "Nalozi");
            model.addAttribute("accounts", accounts.list());
            model.addAttribute("roles", Role.values());
            model.addAttribute("editMode", false);
            return "accounts";
        }
    }

    // UPDATE
    @PostMapping("/{id}")
    public String update(@PathVariable String id,
            @ModelAttribute("form") Account form,
            BindingResult errors,
            Model model,
            HttpSession session) {
        if (!Sessions.isAdmin(session))
            return "redirect:/";

        // ensure editing the correct record
        form.setId(id);

        // keep old password if left blank
        var existing = accounts.findById(id).orElse(null);
        if (existing == null)
            return "redirect:/accounts";
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            form.setPassword(existing.getPassword());
        }

        // keep role if null
if (form.getRole() == null) {
  form.setRole(existing.getRole());
}

        // basic validations (email/name cannot be blank)
        if (form.getEmail() == null || form.getEmail().isBlank()) {
            errors.rejectValue("email", "required", "Email je obavezan.");
        }
        if (form.getName() == null || form.getName().isBlank()) {
            errors.rejectValue("name", "required", "Ime je obavezno.");
        }

        if (errors.hasErrors()) {
            model.addAttribute("pageTitle", "Nalozi");
            model.addAttribute("accounts", accounts.list());
            model.addAttribute("roles", Role.values());
            model.addAttribute("editMode", true);
            return "accounts";
        }

        try {
            accounts.update(form);

            // refresh session if admin edited himself
            var current = Sessions.getUser(session);
            if (current != null && current.getId().equals(id)) {
                Sessions.setUser(session, accounts.findById(id).orElse(current));
            }

            return "redirect:/accounts";
        } catch (IllegalArgumentException ex) {
            errors.rejectValue("email", "duplicate", ex.getMessage());
            model.addAttribute("pageTitle", "Nalozi");
            model.addAttribute("accounts", accounts.list());
            model.addAttribute("roles", Role.values());
            model.addAttribute("editMode", true);
            return "accounts";
        }
    }

    // DELETE
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, HttpSession session) {
        if (!Sessions.isAdmin(session))
            return "redirect:/";
        accounts.delete(id);

        // if admin deleted himself, logout
        var current = Sessions.getUser(session);
        if (current != null && current.getId().equals(id)) {
            Sessions.clear(session);
            return "redirect:/";
        }
        return "redirect:/accounts";
    }
}
