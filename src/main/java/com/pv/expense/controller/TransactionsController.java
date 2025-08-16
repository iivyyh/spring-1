package com.pv.expense.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pv.expense.model.Category;
import com.pv.expense.model.Tag;
import com.pv.expense.model.Transaction;
import com.pv.expense.service.CategoryService;
import com.pv.expense.service.TagService;
import com.pv.expense.service.TransactionService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/transactions")
public class TransactionsController {

    private TransactionService transactions;
    private CategoryService categories;
    private TagService tags;

    public TransactionsController(TransactionService transactions, CategoryService categories, TagService tagService) {
        this.transactions = transactions;
        this.categories = categories;
        this.tags = tagService;
    }

    // Utility: ensure a user is logged in; return their id or null
    private String currentUserId(HttpSession session) {
        Object cu = session.getAttribute("currentUser");
        if (cu == null)
            return null;
        // currentUser is your account object (from Accounts flow). It must expose
        // getId()
        try {
            return (String) cu.getClass().getMethod("getId").invoke(cu);
        } catch (Exception e) {
            return null;
        }
    }

    @GetMapping
    public String page(Model model, HttpSession session) {
        String userId = currentUserId(session);
        if (userId == null)
            return "redirect:/login";

        List<Transaction> list = transactions.forAccount(userId);
        // List<Category> cats = categories.all();
        // var catNames = cats.stream().collect(Collectors.toMap(
        // Category::getId, Category::getName));

        // Balance + Income/Expenses like in React
        BigDecimal total = list.stream().map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal income = list.stream().map(Transaction::getAmount)
                .filter(a -> a.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expense = list.stream().map(Transaction::getAmount)
                .filter(a -> a.compareTo(BigDecimal.ZERO) < 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add).abs();

        model.addAttribute("pageTitle", "Transakcije");
        model.addAttribute("active", "transactions");
        // model.addAttribute("catNames", catNames);
        model.addAttribute("list", list);

        model.addAttribute("total", total);
        model.addAttribute("income", income);
        model.addAttribute("expense", expense);

        // empty form by default
        model.addAttribute("form", Map.of(
                "id", "",
                "text", "",
                "amount", "",
                "categoryId", "",
                "tags", ""));
        model.addAttribute("edit", false);
        return "transactions";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable String id, Model model, HttpSession session) {
        String userId = currentUserId(session);
        if (userId == null)
            return "redirect:/login";

        Optional<Transaction> opt = transactions.find(id);
        if (opt.isEmpty() || !userId.equals(opt.get().getAccountId())) {
            // not found or not your item
            return "redirect:/transactions";
        }

        // rebuild page with list + form populated
        List<Transaction> list = transactions.forAccount(userId);
        // List<Category> cats = categories.all();
        // var catNames = cats.stream().collect(Collectors.toMap(
        // Category::getId, Category::getName));

        BigDecimal total = list.stream().map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal income = list.stream().map(Transaction::getAmount)
                .filter(a -> a.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expense = list.stream().map(Transaction::getAmount)
                .filter(a -> a.compareTo(BigDecimal.ZERO) < 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add).abs();

        Transaction t = opt.get();

        model.addAttribute("pageTitle", "Transakcije");
        model.addAttribute("active", "transactions");
        // model.addAttribute("catNames", catNames);
        model.addAttribute("list", list);

        model.addAttribute("total", total);
        model.addAttribute("income", income);
        model.addAttribute("expense", expense);

        // build "#tag1 #tag2" from stored IDs
        var idToName = tags.all().stream()
                .collect(Collectors.toMap(Tag::getId, Tag::getName));
        String tagsText = (t.getTagIds() == null ? List.<String>of() : t.getTagIds()).stream()
                .map(idToName::get)
                .filter(Objects::nonNull)
                .map(n -> "#" + n)
                .collect(Collectors.joining(" "));

        model.addAttribute("form", Map.of(
                "id", t.getId(),
                "text", t.getText(),
                "amount", t.getAmount().toPlainString(),
                "categoryId", t.getCategoryId(),
                "tags", tagsText));
        model.addAttribute("edit", true);
        return "transactions";
    }

    @PostMapping
    public String create(@RequestParam Map<String, String> form,
            Model model, HttpSession session) {
        String userId = currentUserId(session);
        if (userId == null)
            return "redirect:/login";

        String text = String.valueOf(form.get("text")).trim();
        String amountStr = String.valueOf(form.get("amount")).trim();
        String categoryId = String.valueOf(form.get("categoryId")).trim();

        String tagsText = String.valueOf(form.get("tags"));

        String error = validate(text, amountStr, categoryId); // tags optional
        if (error != null) {
            return rebuildWithError(model, session, Map.of(
                    "id", "", "text", text, "amount", amountStr, "categoryId", categoryId, "tags", tagsText),
                    false, error);
        }

        var tagNames = parseHashtags(tagsText);
        var ensured = tags.getOrCreateAll(tagNames);
        var tagIds = ensured.stream().map(Tag::getId).toList();

        BigDecimal amount = new BigDecimal(amountStr);
        transactions.create(userId, text, amount, categoryId, tagIds);

        return "redirect:/transactions";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable String id,
            @RequestParam Map<String, String> form,
            Model model, HttpSession session) {
        String userId = currentUserId(session);
        if (userId == null)
            return "redirect:/login";

        Optional<Transaction> opt = transactions.find(id);
        if (opt.isEmpty() || !userId.equals(opt.get().getAccountId())) {
            return "redirect:/transactions";
        }

        String text = String.valueOf(form.get("text")).trim();
        String amountStr = String.valueOf(form.get("amount")).trim();
        String categoryId = String.valueOf(form.get("categoryId")).trim();
        String tagsText = String.valueOf(form.get("tags"));

        String error = validate(text, amountStr, categoryId);
        if (error != null) {
            return rebuildWithError(model, session, Map.of(
                    "id", id, "text", text, "amount", amountStr, "categoryId", categoryId, "tags", tagsText),
                    true, error);
        }

        var tagNames = parseHashtags(tagsText);
        var ensured = tags.getOrCreateAll(tagNames);
        var tagIds = ensured.stream().map(Tag::getId).toList();

        Transaction t = opt.get();
        t.setText(text);
        t.setAmount(new BigDecimal(amountStr));
        t.setCategoryId(categoryId);
        t.setTagIds(tagIds);
        transactions.update(t);

        return "redirect:/transactions";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, HttpSession session) {
        String userId = currentUserId(session);
        if (userId == null)
            return "redirect:/login";

        Optional<Transaction> opt = transactions.find(id);
        if (opt.isPresent() && userId.equals(opt.get().getAccountId())) {
            transactions.delete(id);
        }
        return "redirect:/transactions";
    }

    // --- helpers ---

    private String validate(String text, String amountStr, String categoryId) {
        if (!StringUtils.hasText(text)) {
            return "Opis je obavezan.";
        }
        if (!StringUtils.hasText(amountStr)) {
            return "Iznos je obavezan.";
        }
        try {
            BigDecimal a = new BigDecimal(amountStr);
            if (a.compareTo(BigDecimal.ZERO) == 0)
                return "Iznos ne može biti nula.";
        } catch (NumberFormatException ex) {
            return "Iznos mora biti broj.";
        }
        if (!StringUtils.hasText(categoryId)) {
            return "Morate izabrati kategoriju.";
        }
        return null;
    }

    private String rebuildWithError(Model model, HttpSession session,
            Map<String, String> formData,
            boolean edit, String error) {
        String userId = currentUserId(session);

        List<Transaction> list = transactions.forAccount(userId);
        List<Category> cats = categories.all();

        // recompute summary
        // (same code as above, kept verbose for clarity)
        var total = list.stream().map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var income = list.stream().map(Transaction::getAmount)
                .filter(a -> a.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var expense = list.stream().map(Transaction::getAmount)
                .filter(a -> a.compareTo(BigDecimal.ZERO) < 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add).abs();

        model.addAttribute("pageTitle", "Transakcije");
        model.addAttribute("active", "transactions");
        // model.addAttribute("categories", cats);
        model.addAttribute("list", list);
        model.addAttribute("total", total);
        model.addAttribute("income", income);
        model.addAttribute("expense", expense);
        model.addAttribute("form", formData);
        model.addAttribute("edit", edit);
        model.addAttribute("error", error);
        return "transactions";
    }

    // Always provide categories to the view
    @ModelAttribute("categories")
    public List<Category> categoriesModel() {
        return categories.all();
    }

    // Also provide a lookup map id -> name
    @ModelAttribute("catNames")
    public Map<String, String> catNamesModel() {
        return categories.all().stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
    }

    @GetMapping("/{id}")
    public String openByClick(@PathVariable String id) {
        // keep routes consistent with Accounts (click = open form)
        return "redirect:/transactions/" + id + "/edit";
    }

    /* ---------- helpers ---------- */

    // split by whitespace; strip '#'; keep a-z0-9_-; lower; dedupe preserving order
    private List<String> parseHashtags(String input) {
        if (input == null)
            return List.of();
        var parts = input.trim().split("\\s+");
        var out = new java.util.LinkedHashSet<String>();
        for (var p : parts) {
            var s = p.trim();
            if (s.startsWith("#"))
                s = s.substring(1);
            s = s.toLowerCase().replaceAll("[^a-z0-9_-]", "");
            if (!s.isBlank())
                out.add(s);
        }
        return new java.util.ArrayList<>(out);
    }

    // Always provide categories (already there)

    // Provide tag id -> name map for rendering chips
    @ModelAttribute("tagNames")
    public Map<String, String> tagNamesModel() {
        return tags.all().stream().collect(Collectors.toMap(Tag::getId, Tag::getName));
    }

}
