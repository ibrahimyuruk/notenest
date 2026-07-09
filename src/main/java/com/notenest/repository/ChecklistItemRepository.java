package com.notenest.repository;

import com.notenest.model.ChecklistItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChecklistItemRepository extends JpaRepository<ChecklistItem, Long> {
    // Gerekirse ek sorgular eklenebilir
}
