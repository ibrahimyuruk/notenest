package com.notenest.controller;

import com.notenest.model.Checklist;
import com.notenest.model.User;
import com.notenest.repository.UserRepository;
import com.notenest.service.ChecklistService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/checklists")
public class ChecklistController {

    private final ChecklistService checklistService;
    private final UserRepository userRepository;

    public ChecklistController(ChecklistService checklistService, UserRepository userRepository) {
        this.checklistService = checklistService;
        this.userRepository = userRepository;
    }

    private User me(UserDetails ud){
        return userRepository.findByEmail(ud.getUsername())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }

    @GetMapping
    public String list(Model model, @AuthenticationPrincipal UserDetails ud) {
        if (ud == null) return "redirect:/login";
        User user = me(ud);
        List<Checklist> cls = checklistService.listByOwner(user);
        // lazy init
        cls.forEach(c -> c.getItems().size());
        model.addAttribute("checklists", cls);
        return "checklists";
    }

    // Grup sayfasından yeni formu açmak için: /checklists/new?group={ID}
    @GetMapping("/new")
    public String newForm(Model model,
                          @AuthenticationPrincipal UserDetails ud,
                          @RequestParam(value = "group", required = false) Long groupId) {
        if (ud == null) return "redirect:/login";
        model.addAttribute("groupId", groupId);
        model.addAttribute("checklist", new Checklist());
        return "checklist-form";
    }

    @PostMapping("/save")
    public String save(@RequestParam String title,
                       @RequestParam(required = false) String description,
                       @RequestParam(required = false, name = "itemContents") List<String> itemContents,
                       @RequestParam(required = false, name = "itemCompleted") List<String> itemCompletedFlags,
                       @RequestParam(value = "groupId", required = false) Long groupId,
                       @AuthenticationPrincipal UserDetails ud,
                       RedirectAttributes ra) {
        if (ud == null) return "redirect:/login";
        User owner = me(ud);

        checklistService.create(owner, groupId, title, description, itemContents, itemCompletedFlags);
        ra.addFlashAttribute("success", "Checklist oluşturuldu.");
        // 🔧 redirect düzeltildi
        return (groupId != null) ? "redirect:/groups/notes/" + groupId : "redirect:/checklists";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id,
                           Model model,
                           @AuthenticationPrincipal UserDetails ud) {
        if (ud == null) return "redirect:/login";
        Checklist cl = checklistService.getById(id);
        Long groupId = (cl.getGroup() != null) ? cl.getGroup().getId() : null;
        model.addAttribute("groupId", groupId);
        model.addAttribute("checklist", cl);
        return "checklist-form";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String title,
                         @RequestParam(required = false) String description,
                         @RequestParam(required = false, name = "itemIds") List<Long> itemIds,
                         @RequestParam(required = false, name = "itemContents") List<String> itemContents,
                         @RequestParam(required = false, name = "itemCompleted") List<String> itemCompletedFlags,
                         @RequestParam(value = "groupId", required = false) Long groupId,
                         @AuthenticationPrincipal UserDetails ud,
                         RedirectAttributes ra) {
        if (ud == null) return "redirect:/login";
        User owner = me(ud);

        checklistService.update(owner, id, title, description, itemIds, itemContents, itemCompletedFlags);
        ra.addFlashAttribute("success", "Checklist güncellendi.");
        // 🔧 redirect düzeltildi
        return (groupId != null) ? "redirect:/groups/notes/" + groupId : "redirect:/checklists";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         @RequestParam(value = "groupId", required = false) Long groupId,
                         @AuthenticationPrincipal UserDetails ud,
                         RedirectAttributes ra) {
        if (ud == null) return "redirect:/login";
        checklistService.deleteChecklist(me(ud), id);
        ra.addFlashAttribute("success", "Checklist silindi.");
        // 🔧 redirect düzeltildi
        return (groupId != null) ? "redirect:/groups/notes/" + groupId : "redirect:/checklists";
    }

    // AJAX: maddeyi tamamla/geri al
    @PatchMapping("/items/{itemId}/toggle")
    @ResponseBody
    public ResponseEntity<String> toggleItem(@PathVariable Long itemId,
                                             @AuthenticationPrincipal UserDetails ud) {
        if (ud == null) return ResponseEntity.status(401).body("unauthorized");
        boolean completed = checklistService.toggleItem(me(ud), itemId).isCompleted();
        return ResponseEntity.ok(completed ? "completed" : "active");
    }

    // AJAX: madde sil
    @DeleteMapping("/items/{itemId}")
    @ResponseBody
    public ResponseEntity<Void> deleteItem(@PathVariable Long itemId,
                                           @AuthenticationPrincipal UserDetails ud) {
        if (ud == null) return ResponseEntity.status(401).build();
        checklistService.deleteItem(me(ud), itemId);
        return ResponseEntity.noContent().build();
    }
}
