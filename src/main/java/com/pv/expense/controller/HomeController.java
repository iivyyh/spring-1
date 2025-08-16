package com.pv.expense.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.pv.expense.util.Sessions;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

  @GetMapping({ "/", "/home" })
  public String home(HttpSession session, Model model) {
    model.addAttribute("pageTitle", "Početna");
    model.addAttribute("active", "home");

    var user = Sessions.getUser(session);
    if (user == null)
      return "home"; // guest sees home
    if (user.getRole() == com.pv.expense.model.Role.Admin)
      return "redirect:/accounts";
    return "redirect:/my-account";
  }

  @GetMapping("/about")
  public String about(Model model) {
    model.addAttribute("pageTitle", "O nama");
    model.addAttribute("active", "about");
    return "about";
  }

}
