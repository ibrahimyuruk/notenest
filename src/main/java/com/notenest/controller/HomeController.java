package com.notenest.controller;

import com.notenest.model.User;
import com.notenest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/")
    public String redirectToHome() {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String home(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails != null) {
            String email = userDetails.getUsername(); // Giriş artık email ile
            User user = userRepository.findByEmail(email).orElse(null);
            if (user != null) {
                model.addAttribute("username", user.getUsername());
            }
        }
        return "home"; // Thymeleaf sayfa adı
    }
}

