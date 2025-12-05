package com.smart.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.smart.dao.UserRepository;
import com.smart.entities.User;
import jakarta.servlet.http.HttpSession;
import com.smart.helper.Message;

@Controller
public class LoginController {

    @Autowired
    private UserRepository userRepository;

    // Show Login Page
    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("title", "Login - Smart Contact Manager");
        return "login";
    }

    // Handle Login Form
    @PostMapping("/do_login")
    public String doLogin(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            HttpSession session,
            Model model) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            session.setAttribute("message", new Message("User not found!", "alert-danger"));
            return "redirect:/login";
        }

        if (!user.getPassword().equals(password)) {
            session.setAttribute("message", new Message("Invalid Password!", "alert-danger"));
            return "redirect:/login";
        }

        // Success
        session.setAttribute("message", new Message("Login Successful!", "alert-success"));
        session.setAttribute("loggedUser", user);

        return "redirect:/dashboard";  // Redirect to home page
    }
}
