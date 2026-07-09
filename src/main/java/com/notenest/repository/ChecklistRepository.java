/*package com.notenest.repository;

import com.notenest.model.Checklist;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChecklistRepository extends JpaRepository<Checklist, Long> {

    List<Checklist> findByOwner_IdOrderByIdDesc(Long ownerId);

    // 🔹 Grup sayfasında listelemek için
    List<Checklist> findByGroup_IdOrderByIdDesc(Long groupId);

    @EntityGraph(attributePaths = "items")
    Optional<Checklist> findWithItemsById(Long id);
}
*/package com.notenest.repository;

import com.notenest.model.Checklist;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChecklistRepository extends JpaRepository<Checklist, Long> {

    // Kişisel checklist: yalnızca group IS NULL
    List<Checklist> findByOwner_IdAndGroupIsNullOrderByIdDesc(Long ownerId);

    // Grup sayfası için
    List<Checklist> findByGroup_IdOrderByIdDesc(Long groupId);

    @EntityGraph(attributePaths = "items")
    Optional<Checklist> findWithItemsById(Long id);
}
