package com.notenest.service;

import com.notenest.model.User;
import com.notenest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Email not found: " + email));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail()) // 🔹 burada email kullanıyoruz
                .password(user.getPassword())
                .authorities("USER")
                .build();
    }
}
