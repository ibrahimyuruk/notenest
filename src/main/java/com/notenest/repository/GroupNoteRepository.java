package com.notenest.repository;

import com.notenest.model.GroupNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupNoteRepository extends JpaRepository<GroupNote, Long> {
    List<GroupNote> findByGroupId(Long groupId);
}
