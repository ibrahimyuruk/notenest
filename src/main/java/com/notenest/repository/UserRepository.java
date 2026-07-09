package com.notenest.repository;

import com.notenest.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);              // ✅ Şifre sıfırlama için eklendi

    Optional<User> findByResetToken(String resetToken);    // ✅ Token ile kullanıcıyı bulmak için

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);


}
