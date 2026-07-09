package com.notenest.service;

import com.notenest.model.Group;
import com.notenest.model.GroupNote;
import com.notenest.model.User;
import com.notenest.repository.GroupRepository;
import com.notenest.repository.UserRepository;
import com.notenest.repository.GroupNoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    @Autowired
    private GroupNoteRepository groupNoteRepository; // ✅ Grup Notları için repository

    public GroupService(GroupRepository groupRepository, UserRepository userRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    // --- Grup İşlemleri ---

    // Yeni grup oluştur
    public Group createGroup(String name, String description, User creator) {
        Group group = new Group();
        group.setName(name);
        group.setDescription(description);
        group.setCreatedBy(creator);

        // Oluşturan kişi hem üye hem admin olur
        group.addMember(creator);
        group.addAdmin(creator);

        return groupRepository.save(group);
    }

    // Tüm grupları listele
    public List<Group> getAllGroups() {
        return groupRepository.findAll();
    }

    // ID ile grup bul
    public Optional<Group> getGroupById(Long id) {
        return groupRepository.findById(id);
    }

    // Kullanıcının üye olduğu grupları listele
    public List<Group> getGroupsByMember(User user) {
        return groupRepository.findGroupsByMember(user);
    }

    // Kullanıcının admin olduğu grupları listele
    public List<Group> getGroupsByAdmin(User user) {
        return groupRepository.findGroupsByAdmin(user);
    }

    // 🔹 Controller'da kullanılan method (ID ile)
    public List<Group> getGroupsForUser(Long userId) {
        return groupRepository.findByMembers_Id(userId);
    }

    // --- Üye İşlemleri ---

    public void addMember(Long groupId, Long userId) {
        Group group = groupRepository.findById(groupId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();

        group.addMember(user);
        groupRepository.save(group);
    }

    public void removeMember(Long groupId, Long userId) {
        Group group = groupRepository.findById(groupId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();

        group.removeMember(user);
        groupRepository.save(group);
    }

    // --- Admin İşlemleri ---

    public void addAdmin(Long groupId, Long userId) {
        Group group = groupRepository.findById(groupId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();

        group.addAdmin(user);
        groupRepository.save(group);
    }

    public void removeAdmin(Long groupId, Long userId) {
        Group group = groupRepository.findById(groupId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();

        group.removeAdmin(user);
        groupRepository.save(group);
    }
    public void makeAdmin(Long groupId, Long userId) {
        addAdmin(groupId, userId);
    }


    // --- Grup Notu İşlemleri ---

    // 1️⃣ Grup notunu ID ile bul
    public Optional<GroupNote> getGroupNoteById(Long id) {
        return groupNoteRepository.findById(id);
    }

    // 2️⃣ Grup notunu kaydet/güncelle
    public void saveGroupNote(GroupNote note) {
        groupNoteRepository.save(note);
    }

    // 3️⃣ Grup notunu sil
    public void deleteGroupNoteById(Long id) {
        groupNoteRepository.deleteById(id);
    }

    public Group updateGroupDetails(Long id, String name ,String description, User currentUser){
        Group g=groupRepository.findById(id).orElseThrow();
        if(!g.getAdmins().contains(currentUser)) throw new RuntimeException("Yetki yok");
        g.setName(name);
        g.setDescription(description);
        return groupRepository.save(g);
    }
}
