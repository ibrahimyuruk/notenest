/*package com.notenest.controller;

import com.notenest.model.User;
import com.notenest.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String loginPage() {
        return "login"; // templates/login.html
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String processRegistration(@ModelAttribute("user") @Valid User user, Model model) {
        if (userRepository.existsByUsername(user.getUsername())) {
            model.addAttribute("usernameError", "Bu kullanıcı adı zaten alınmış.");
            return "register";
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            model.addAttribute("emailError", "Bu e-posta adresi zaten kayıtlı.");
            return "register";
        }

        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);
        userRepository.save(user);

        return "redirect:/login";
    }
}*/
/*
package com.notenest.controller;

import com.notenest.model.User;
import com.notenest.repository.UserRepository;
import com.notenest.service.GroupInviteService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private GroupInviteService inviteService;

    @GetMapping("/login")
    public String loginPage() {
        return "login"; // templates/login.html
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model, @RequestParam(required = false) Long inviteId, HttpSession session) {
        model.addAttribute("user", new User());

        // Eğer davet linki ile geldiyse session'a kaydedelim
        if (inviteId != null) {
            session.setAttribute("pendingInviteId", inviteId);
        }

        return "register";
    }

    @PostMapping("/register")
    public String processRegistration(@ModelAttribute("user") @Valid User user, HttpSession session, Model model) {
        if (userRepository.existsByUsername(user.getUsername())) {
            model.addAttribute("usernameError", "Bu kullanıcı adı zaten alınmış.");
            return "register";
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            model.addAttribute("emailError", "Bu e-posta adresi zaten kayıtlı.");
            return "register";
        }

        // Şifreyi hashle ve kaydet
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        // Eğer davet varsa kabul et
        Long pendingInviteId = (Long) session.getAttribute("pendingInviteId");
        if (pendingInviteId != null) {
            inviteService.acceptInvite(pendingInviteId);
            session.removeAttribute("pendingInviteId");
        }

        return "redirect:/login";
    }

    // ✅ Login sonrası otomatik invite kabulü
    @GetMapping("/after-login")
    public String afterLogin(HttpSession session, @AuthenticationPrincipal UserDetails userDetails) {
        Long pendingInviteId = (Long) session.getAttribute("pendingInviteId");
        if (pendingInviteId != null) {
            inviteService.acceptInvite(pendingInviteId);
            session.removeAttribute("pendingInviteId");
        }
        return "redirect:/groups";
    }
}
*/
package com.notenest.controller;

import com.notenest.model.User;
import com.notenest.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService; // CustomUserDetailsService bu interface'i uygular
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // CustomUserDetailsService, UserDetailsService olarak enjekte edilecek
    @Autowired
    private UserDetailsService userDetailsService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // Davet linkinden ?email=... gelirse formu önceden doldur
    @GetMapping("/register")
    public String showRegisterForm(Model model,
                                   @RequestParam(value = "email", required = false) String email) {
        User u = new User();
        if (email != null && !email.isBlank()) {
            u.setEmail(email);
        }
        model.addAttribute("user", u);
        return "register";
    }

    @PostMapping("/register")
    public String processRegistration(@ModelAttribute("user") @Valid User user,
                                      HttpSession session,
                                      Model model) {
        if (userRepository.existsByUsername(user.getUsername())) {
            model.addAttribute("usernameError", "Bu kullanıcı adı zaten alınmış.");
            return "register";
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            model.addAttribute("emailError", "Bu e-posta adresi zaten kayıtlı.");
            return "register";
        }

        // Kullanıcıyı oluştur
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        // Otomatik login
        UserDetails details = userDetailsService.loadUserByUsername(user.getEmail());
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);

        // Davet akışına devam
        if (session.getAttribute("pendingJoinGroupId") != null) {
            return "redirect:/groups/invite/review";
        }

        // Normal akış
        return "redirect:/home";
    }
}
