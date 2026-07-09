package com.notenest.controller;

import com.notenest.model.Group;
import com.notenest.model.GroupNote;
import com.notenest.model.User;
import com.notenest.repository.GroupNoteRepository;
import com.notenest.repository.GroupRepository;
import com.notenest.repository.UserRepository;
import com.notenest.service.ChecklistService;
import com.notenest.service.EmailService;
import com.notenest.service.GroupService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/groups")
public class GroupController {

    @Autowired private GroupRepository groupRepository;
    @Autowired private GroupNoteRepository groupNoteRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private GroupService groupService;
    @Autowired private EmailService emailService;

    // 🔹 YENİ: sadece servis enjeksiyonu (yeni class yok)
    @Autowired private ChecklistService checklistService;

    // 🔹 YENİ: base URL (mail davet linkleri için)
    @Value("${app.base-url}")
    private String baseUrl;

    // 1 Kullanıcının gruplarını listele
    @GetMapping
    public String listGroupNotes(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) return "redirect:/login";

        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user == null) {
            model.addAttribute("groups", List.of());
            return "my-groups";
        }

        List<Group> groups = groupService.getGroupsForUser(user.getId())
                .stream().filter(g -> g != null).toList();

        // lazy init
        for (Group g : groups) {
            g.getGroupNotes().size();
        }

        model.addAttribute("groups", groups);
        model.addAttribute("userId", user.getId());
        model.addAttribute("currentUser", user);
        return "my-groups";
    }

    // 2 Yeni grup oluşturma formu
    @GetMapping("/new")
    public String showCreateGroupForm(Model model) {
        model.addAttribute("group", new Group());
        return "create-group";
    }

    // 3 Yeni grup oluştur
    @PostMapping("/new")
    public String createGroup(@ModelAttribute("group") Group group,
                              @RequestParam(required = false, name = "memberEmails") List<String> emails,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        if (userDetails == null) return "redirect:/login";

        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

        group.setCreatedBy(user);
        group.getMembers().add(user);
        group.getAdmins().add(user);
        group.setCreatedAt(LocalDateTime.now());
        group.setUpdatedAt(LocalDateTime.now());
        groupRepository.save(group);

        if (emails != null) {
            for (String email : emails) {
                if (email != null && !email.isBlank()) {
                    String inviteLink = baseUrl + "/groups/invite/" + group.getId()
                            + "?email=" + URLEncoder.encode(email.trim(), StandardCharsets.UTF_8);
                    emailService.sendInviteEmail(email, group.getName(), inviteLink);
                }
            }
        }

        redirectAttributes.addFlashAttribute("success", "Grup oluşturuldu ve davetler gönderildi!");
        return "redirect:/groups";
    }

    // 4 Grup davet sayfası (eski: detay)
    @GetMapping("/{id}")
    public String showGroupDetail(@PathVariable Long id, Model model) {
        Group group = groupRepository.findById(id).orElse(null);
        if (group == null) {
            return "redirect:/groups";
        }
        model.addAttribute("group", group);
        return "group-invite";
    }

    // 5 Grup notlarını listele (GRUP SAYFASI)
    @GetMapping("/notes/{id}")
    public String viewGroupNotes(@PathVariable Long id,
                                 Model model,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) return "redirect:/login";

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grup bulunamadı"));

        User currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        boolean isAdmin = group.getAdmins().contains(currentUser);

        model.addAttribute("group", group);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("currentUser", currentUser);

        // 🔹 EK: Grup checklistlerini da sayfaya ver
        model.addAttribute("groupChecklists", checklistService.listByGroup(id));

        return "group-notes";
    }

    // 6 Yeni grup notu formu
    @GetMapping("/notes/new/{id}")
    public String showCreateGroupNoteForm(@PathVariable Long id, Model model) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grup bulunamadı"));

        model.addAttribute("group", group);
        model.addAttribute("groupNote", new GroupNote());
        return "group-note-form";
    }

    // 7 Yeni grup notu kaydet
    @PostMapping("/notes/new/{id}")
    public String createGroupNote(@PathVariable Long id,
                                  @ModelAttribute GroupNote groupNote) {
        groupNote.setId(null);

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grup bulunamadı"));

        groupNote.setGroup(group);
        groupNoteRepository.save(groupNote);

        return "redirect:/groups/notes/" + id;
    }

    // 8 Grup notu düzenleme formu
    @GetMapping("/notes/edit/{noteId}")
    public String showEditGroupNoteForm(@PathVariable Long noteId, Model model) {
        GroupNote note = groupService.getGroupNoteById(noteId)
                .orElseThrow(() -> new RuntimeException("Grup notu bulunamadı"));

        model.addAttribute("groupNote", note);
        model.addAttribute("group", note.getGroup());
        return "group-note-form";
    }

    // 9 Grup notu güncelle
    @PostMapping("/notes/edit/{noteId}")
    public String updateGroupNote(@PathVariable Long noteId,
                                  @ModelAttribute("groupNote") GroupNote updatedNote,
                                  RedirectAttributes redirectAttributes) {
        GroupNote note = groupService.getGroupNoteById(noteId)
                .orElseThrow(() -> new RuntimeException("Grup notu bulunamadı"));

        note.setTitle(updatedNote.getTitle());
        note.setContent(updatedNote.getContent());
        groupService.saveGroupNote(note);

        redirectAttributes.addFlashAttribute("success", "Grup notu güncellendi!");
        return "redirect:/groups/notes/" + note.getGroup().getId();
    }

    // 10 Grup notu sil
    @PostMapping("/notes/delete/{noteId}")
    public String deleteGroupNote(@PathVariable Long noteId,
                                  RedirectAttributes redirectAttributes) {
        GroupNote note = groupService.getGroupNoteById(noteId)
                .orElseThrow(() -> new RuntimeException("Grup notu bulunamadı"));

        Long groupId = note.getGroup().getId();
        groupService.deleteGroupNoteById(noteId);

        redirectAttributes.addFlashAttribute("success", "Grup notu silindi!");
        return "redirect:/groups/notes/" + groupId;
    }

    // Üye çıkar
    @PostMapping("/members/remove")
    @ResponseBody
    public ResponseEntity<?> removeMember(@RequestBody Map<String, Long> request) {
        try {
            Long groupId = request.get("groupId");
            Long userId = request.get("userId");
            groupService.removeMember(groupId, userId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Üye çıkarılırken hata: " + e.getMessage());
        }
    }

    // Admin yap
    @PostMapping("/members/make-admin")
    @ResponseBody
    public ResponseEntity<?> makeAdmin(@RequestBody Map<String, Long> request) {
        try {
            Long groupId = request.get("groupId");
            Long userId = request.get("userId");
            groupService.makeAdmin(groupId, userId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Admin yapılırken hata: " + e.getMessage());
        }
    }

    // Davet akışı — giriş zorlayan davet girişi
    @GetMapping("/invite/{groupId}")
    public String handleInvite(@PathVariable Long groupId,
                               @RequestParam(value = "email", required = false) String invitedEmail,
                               HttpServletRequest request,
                               HttpServletResponse response) {

        groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Grup bulunamadı"));

        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
        } else {
            var s = request.getSession(false);
            if (s != null) s.invalidate();
        }

        HttpSession freshSession = request.getSession(true);
        freshSession.setAttribute("pendingJoinGroupId", groupId);

        if (invitedEmail != null && !invitedEmail.isBlank()) {
            boolean exists = userRepository.findByEmail(invitedEmail).isPresent();
            if (exists) {
                return "redirect:/login";
            } else {
                String q = URLEncoder.encode(invitedEmail, StandardCharsets.UTF_8);
                return "redirect:/register?email=" + q;
            }
        }

        return "redirect:/login";
    }

    // Davet akışı — login sonrası davet onayı
    @GetMapping("/invite/review")
    public String reviewInvite(HttpSession session, Model model) {
        Long groupId = (Long) session.getAttribute("pendingJoinGroupId");
        if (groupId == null) return "redirect:/groups";

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Grup bulunamadı"));
        model.addAttribute("group", group);
        return "group-invite";
    }

    // Davet akışı — katıl (session öncelikli)
    @PostMapping("/join")
    public String joinGroup(@RequestParam(value = "groupId", required = false) Long groupId,
                            HttpSession session,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        if (userDetails == null) return "redirect:/login";

        Long pending = (Long) session.getAttribute("pendingJoinGroupId");
        if (pending != null) groupId = pending;

        if (groupId == null) {
            redirectAttributes.addFlashAttribute("error", "Bekleyen davet bulunamadı.");
            return "redirect:/groups";
        }

        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        Group group = groupRepository.findById(groupId).orElse(null);
        if (user == null || group == null) {
            redirectAttributes.addFlashAttribute("error", "Kullanıcı veya grup bulunamadı.");
            return "redirect:/groups";
        }

        if (!group.getMembers().contains(user)) {
            group.getMembers().add(user);
            group.setUpdatedAt(LocalDateTime.now());
            groupRepository.save(group);
        }

        session.removeAttribute("pendingJoinGroupId");
        redirectAttributes.addFlashAttribute("success", "Gruba başarıyla katıldın!");
        return "redirect:/groups";
    }

    // Davet maili gönder
    @PostMapping("/invite")
    @ResponseBody
    public ResponseEntity<?> inviteMember(@RequestBody Map<String, String> request) {
        try {
            if (!request.containsKey("groupId") || !request.containsKey("email")) {
                return ResponseEntity.badRequest().body("Eksik veri gönderildi.");
            }

            Long groupId;
            try {
                groupId = Long.parseLong(request.get("groupId"));
            } catch (NumberFormatException e) {
                return ResponseEntity.badRequest().body("Geçersiz grup ID.");
            }

            String email = request.get("email").trim();
            if (email.isEmpty()) {
                return ResponseEntity.badRequest().body("E-posta boş olamaz.");
            }

            Optional<Group> optionalGroup = groupRepository.findById(groupId);
            if (optionalGroup.isEmpty()) {
                return ResponseEntity.status(404).body("Grup bulunamadı.");
            }

            Group group = optionalGroup.get();

            String link = baseUrl + "/groups/invite/" + groupId
                    + "?email=" + URLEncoder.encode(email, StandardCharsets.UTF_8);
            emailService.sendInviteEmail(email, group.getName(), link);

            return ResponseEntity.ok("Davet e-postası gönderildi.");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Sunucu hatası: " + e.getMessage());
        }
    }

    // Grup sil
    @PostMapping("/delete/{id}")
    public String deleteGroup(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {

        User currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grup bulunamadı"));

        if (!group.getAdmins().contains(currentUser)) {
            redirectAttributes.addFlashAttribute("error", "Bu işlemi sadece adminler yapabilir.");
            return "redirect:/groups/notes/" + id;
        }

        groupRepository.delete(group);
        redirectAttributes.addFlashAttribute("success", "Grup başarıyla silindi.");
        return "redirect:/groups";
    }

    // Grup düzenleme formu
    @GetMapping("/edit/{id}")
    public String editGroup(@PathVariable Long id,
                            @AuthenticationPrincipal UserDetails userDetails,
                            Model model,
                            RedirectAttributes ra) {
        if (userDetails == null) return "redirect:/login";

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grup bulunamadı"));
        User currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        if (!group.getAdmins().contains(currentUser)) {
            ra.addFlashAttribute("error", "Bu işlemi sadece adminler yapabilir.");
            return "redirect:/groups";
        }
        model.addAttribute("group", group);
        return "edit-group";
    }

    // Grup güncelle
    @PostMapping("/edit/{id}")
    public String updateGroup(@PathVariable Long id,
                              @ModelAttribute("group") Group form,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes ra) {
        if (userDetails == null) return "redirect:/login";

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grup bulunamadı"));
        User currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        if (!group.getAdmins().contains(currentUser)) {
            ra.addFlashAttribute("error", "Bu işlemi sadece adminler yapabilir.");
            return "redirect:/groups";
        }

        group.setName(form.getName());
        group.setDescription(form.getDescription());
        group.setUpdatedAt(LocalDateTime.now());
        groupRepository.save(group);

        ra.addFlashAttribute("success", "Grup bilgileri güncellendi.");
        return "redirect:/groups";
    }
}
