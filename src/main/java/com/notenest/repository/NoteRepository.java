package com.notenest.repository;

import com.notenest.model.Note;
import com.notenest.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByUserId(Long userId); // Kullanıcı ID'sine göre notları getir
}
