/*package com.notenest.controller;

import com.notenest.model.User;
import com.notenest.repository.UserRepository;
import com.notenest.service.EmailService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Controller
public class ForgotPasswordController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // Şifremi Unuttum Sayfası Gösterimi
    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password";
    }

    // Şifremi Unuttum POST (AJAX için)
    @PostMapping("/forgot-password")
    @ResponseBody
    public String processForgotPasswordAjax(@RequestParam("email") String email, HttpServletRequest request) {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setTokenExpiryDate(LocalDateTime.now().plusMinutes(30));
            userRepository.save(user);

            String resetUrl = request.getRequestURL().toString().replace(request.getServletPath(), "")
                    + "/reset-password?token=" + token;

            emailService.sendResetLink(email, resetUrl);
        }

        return "Eğer e-posta kayıtlıysa sıfırlama linki gönderildi.";
    }

    // Şifre sıfırlama sayfası GET
    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam("token") String token, Model model) {
        Optional<User> optionalUser = userRepository.findByResetToken(token);

        if (optionalUser.isEmpty() || optionalUser.get().getTokenExpiryDate().isBefore(LocalDateTime.now())) {
            model.addAttribute("message", "Geçersiz ya da süresi dolmuş bağlantı.");
            return "forgot-password";
        }

        model.addAttribute("token", token);
        return "reset-password";
    }

    // Yeni şifreyi kaydetme işlemi
    @PostMapping("/reset-password")
    public String handleResetPassword(@RequestParam("token") String token,
                                      @RequestParam("password") String newPassword,
                                      Model model) {

        Optional<User> optionalUser = userRepository.findByResetToken(token);

        if (optionalUser.isEmpty() || optionalUser.get().getTokenExpiryDate().isBefore(LocalDateTime.now())) {
            model.addAttribute("message", "Şifre sıfırlama bağlantısı geçersiz veya süresi dolmuş.");
            return "forgot-password";
        }

        User user = optionalUser.get();
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setTokenExpiryDate(null);
        userRepository.save(user);

        return "redirect:/login?resetSuccess";
    }
}
*/package com.notenest.controller;

import com.notenest.model.User;
import com.notenest.repository.UserRepository;
import com.notenest.service.EmailService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Controller
public class ForgotPasswordController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // Şifremi Unuttum Sayfası Gösterimi
    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password";
    }

    // Şifremi Unuttum POST işlemi
    @PostMapping("/forgot-password")
    @ResponseBody
    public String processForgotPassword(@RequestParam("email") String email, HttpServletRequest request) {
        System.out.println("📥 Kullanıcı e-posta girdi: " + email);

        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setTokenExpiryDate(LocalDateTime.now().plusMinutes(30));
            userRepository.save(user);

            String resetUrl = request.getRequestURL().toString().replace(request.getServletPath(), "")
                    + "/reset-password?token=" + token;

            System.out.println("🔗 Reset link: " + resetUrl);
            emailService.sendResetLink(email, resetUrl);

            return "success:Sıfırlama bağlantısı e-postanıza gönderildi.";
        } else {
            return "error:Bu e-posta adresine ait hesap bulunmamaktadır.";
        }
    }

    // Şifre sıfırlama sayfası GET
    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam("token") String token, org.springframework.ui.Model model) {
        Optional<User> optionalUser = userRepository.findByResetToken(token);

        if (optionalUser.isEmpty() || optionalUser.get().getTokenExpiryDate().isBefore(LocalDateTime.now())) {
            model.addAttribute("message", "Geçersiz ya da süresi dolmuş bağlantı.");
            return "forgot-password";
        }

        model.addAttribute("token", token);
        return "reset-password";
    }

    // Yeni şifreyi kaydetme işlemi
    @PostMapping("/reset-password")
    public String handleResetPassword(@RequestParam("token") String token,
                                      @RequestParam("password") String newPassword,
                                      org.springframework.ui.Model model) {

        Optional<User> optionalUser = userRepository.findByResetToken(token);

        if (optionalUser.isEmpty() || optionalUser.get().getTokenExpiryDate().isBefore(LocalDateTime.now())) {
            model.addAttribute("message", "Şifre sıfırlama bağlantısı geçersiz veya süresi dolmuş.");
            return "forgot-password";
        }

        User user = optionalUser.get();
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setTokenExpiryDate(null);
        userRepository.save(user);

        return "redirect:/login?resetSuccess";
    }
}
