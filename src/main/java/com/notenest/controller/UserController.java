/*package com.notenest.controller;

import com.notenest.model.User;
import com.notenest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // PROFİL SAYFASINI GÖSTER
    @GetMapping("/profile")
    public String showProfilePage(Model model, Principal principal) {
        String username = principal.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        model.addAttribute("user", user);
        return "profile";
    }

    // PROFİLİ GÜNCELLE
    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute("user") User formUser, Principal principal) {
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        // Kullanıcı adı ve e-posta güncelle
        user.setUsername(formUser.getUsername());
        user.setEmail(formUser.getEmail());

        // Şifre girildiyse güncelle
        if (formUser.getPassword() != null && !formUser.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(formUser.getPassword()));
        }

        userRepository.save(user);
        return "redirect:/home";
    }
}
*/
/*package com.notenest.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import com.notenest.model.User;
import com.notenest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // PROFİL SAYFASINI GÖSTER
    @GetMapping("/profile")
    public String showProfilePage(Model model, Principal principal) {
        String username = principal.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        model.addAttribute("user", user);
        return "profile";
    }

    // PROFİLİ GÜNCELLE
   /* @PostMapping("/profile")
    public String updateProfile(@ModelAttribute("user") User formUser,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {

        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        // Kullanıcı adı ve e-posta güncelle
        user.setUsername(formUser.getUsername());
        user.setEmail(formUser.getEmail());

        // Şifre girildiyse güncelle
        if (formUser.getPassword() != null && !formUser.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(formUser.getPassword()));
        }

        userRepository.save(user);

        // ✅ Başarı mesajını flash attribute olarak gönder
        redirectAttributes.addFlashAttribute("successMessage", "Bilgileriniz başarıyla güncellendi.");

        // ✅ Sayfa yenilensin diye tekrar profile'a yönlendiriyoruz
        return "redirect:/profile";
    }
    ////
    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute("user") User formUser,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {

        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        boolean usernameChanged = !user.getUsername().equals(formUser.getUsername());
        boolean passwordChanged = formUser.getPassword() != null && !formUser.getPassword().isEmpty();

        user.setUsername(formUser.getUsername());
        user.setEmail(formUser.getEmail());

        if (passwordChanged) {
            user.setPassword(passwordEncoder.encode(formUser.getPassword()));
        }

        userRepository.save(user);

        // 🔒 Kullanıcı adı veya şifre değişmişse logout + login yönlendirmesi
        if (usernameChanged || passwordChanged) {
            SecurityContextHolder.clearContext();
            return "redirect:/login?logout";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Bilgileriniz başarıyla güncellendi.");
        return "redirect:/profile";
    }


}*/
/*
package com.notenest.controller;

import com.notenest.model.User;
import com.notenest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // PROFİL SAYFASI
    @GetMapping("/profile")
    public String showProfilePage(Model model, Principal principal) {
        // Spring Security'den giriş yapan kullanıcının email/username'i
        String email = principal.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        model.addAttribute("user", user);
        return "profile";
    }

    // PROFİL GÜNCELLE
    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute("user") User formUser,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        // Email ve kullanıcı adını güncelle
        user.setUsername(formUser.getUsername());
        user.setEmail(formUser.getEmail());

        // Şifre girildiyse güncelle
        if (formUser.getPassword() != null && !formUser.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(formUser.getPassword()));
        }

        userRepository.save(user);

        redirectAttributes.addFlashAttribute("successMessage", "Bilgileriniz başarıyla güncellendi.");
        return "redirect:/profile";
    }
}
*/
package com.notenest.controller;

import com.notenest.model.User;
import com.notenest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // PROFİL SAYFASI
    @GetMapping("/profile")
    public String showProfilePage(Model model, Principal principal) {
        // Spring Security'den giriş yapan kullanıcının email/username'i
        String email = principal.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        model.addAttribute("user", user);
        return "profile";
    }

    // PROFİL GÜNCELLE
    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute("user") User formUser,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        boolean emailChanged = !user.getEmail().equals(formUser.getEmail());
        boolean passwordChanged = formUser.getPassword() != null && !formUser.getPassword().isEmpty();
        boolean usernameChanged = !user.getUsername().equals(formUser.getUsername());

        // Kullanıcı adını her zaman güncelle
        user.setUsername(formUser.getUsername());

        // Email değişmişse güncelle
        if (emailChanged) {
            user.setEmail(formUser.getEmail());
        }

        // Şifre değişmişse güncelle
        if (passwordChanged) {
            user.setPassword(passwordEncoder.encode(formUser.getPassword()));
        }

        userRepository.save(user);

        // Eğer mail veya şifre değiştiyse login sayfasına yönlendir
        if (emailChanged || passwordChanged) {
            org.springframework.security.core.context.SecurityContextHolder.clearContext();
            return "redirect:/login?updated";
        }

        // Sadece isim değiştiyse başarı mesajı göster
        if (usernameChanged) {
            redirectAttributes.addFlashAttribute("successMessage", "Bilgileriniz başarıyla güncellendi.");
        }

        return "redirect:/profile";
    }
}
