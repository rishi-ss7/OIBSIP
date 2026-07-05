package com.oasisinfobyte.library.controller;

import com.oasisinfobyte.library.model.Role;
import com.oasisinfobyte.library.model.User;
import com.oasisinfobyte.library.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String name,
                            @RequestParam String email,
                            @RequestParam String password,
                            Model model) {
        if (userService.emailExists(email)) {
            model.addAttribute("error", "An account with this email already exists.");
            return "register";
        }
        userService.register(name, email, password);
        model.addAttribute("success", "Registration successful! Please login.");
        return "login";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                         @RequestParam String password,
                         HttpSession session,
                         Model model) {
        Optional<User> userOpt = userService.authenticate(email, password);
        if (userOpt.isEmpty()) {
            model.addAttribute("error", "Invalid email or password.");
            return "login";
        }
        User user = userOpt.get();
        session.setAttribute("loggedInUser", user);

        if (user.getRole() == Role.ADMIN) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/user/dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
