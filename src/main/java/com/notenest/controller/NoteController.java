/*package com.notenest.controller;

import com.notenest.model.Note;
import com.notenest.model.User;
import com.notenest.repository.NoteRepository;
import com.notenest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class NoteController {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/notes")
    public String getAllNotes(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/"; // veya /login
        }

        String username = userDetails.getUsername();
        User user = userRepository.findByUsername(username).orElse(null);

        if (user != null) {
            List<Note> notes = noteRepository.findByUser(user);
            model.addAttribute("notes", notes);
        } else {
            model.addAttribute("notes", List.of()); // boş liste
        }

        return "my-notes";
    }



    @GetMapping("/notes/new")
    public String showNewNoteForm(Model model) {
        model.addAttribute("note", new Note());
        return "note-form";
    }

    @GetMapping("/notes/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model,
                               @AuthenticationPrincipal UserDetails userDetails) {
        Note note = noteRepository.findById(id).orElse(null);

        if (note == null || !note.getUser().getUsername().equals(userDetails.getUsername())) {
            return "redirect:/notes";
        }

        model.addAttribute("note", note);
        return "note-form";
    }

    @PostMapping("/notes/save")
    public String saveNote(@ModelAttribute("note") Note note,
                           @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        User user = userRepository.findByUsername(username).orElse(null);

        if (user != null) {
            note.setUser(user);
            noteRepository.save(note);
        }

        return "redirect:/notes";
    }

    @PostMapping("/notes/delete/{id}")
    public String deleteNote(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails userDetails) {
        Note note = noteRepository.findById(id).orElse(null);

        if (note != null && note.getUser().getUsername().equals(userDetails.getUsername())) {
            noteRepository.delete(note);
        }

        return "redirect:/notes";
    }
}
*/
package com.notenest.controller;

import com.notenest.model.Note;
import com.notenest.model.User;
import com.notenest.repository.NoteRepository;
import com.notenest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class NoteController {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    // Notları listeleme
    @GetMapping("/notes")
    public String getAllNotes(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) return "redirect:/";

        // Email ile User bul
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user == null) {
            model.addAttribute("notes", List.of());
            return "my-notes";
        }

        // Notları user_id ile çek
        List<Note> notes = noteRepository.findByUserId(user.getId());
        model.addAttribute("notes", notes);
        return "my-notes";
    }

    //  Yeni not formu
    @GetMapping("/notes/new")
    public String showNewNoteForm(Model model) {
        model.addAttribute("note", new Note());
        return "note-form";
    }

    // Not düzenleme formu
    @GetMapping("/notes/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model,
                               @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        Note note = noteRepository.findById(id).orElse(null);

        // Kullanıcı yoksa veya bu nota sahip değilse yönlendir
        if (user == null || note == null || !note.getUser().getId().equals(user.getId())) {
            return "redirect:/notes";
        }

        model.addAttribute("note", note);
        return "note-form";
    }

    //  Not kaydetme
    @PostMapping("/notes/save")
    public String saveNote(@ModelAttribute("note") Note note,
                           @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user != null) {
            note.setUser(user); // Foreign key user_id set edilecek
            noteRepository.save(note);
        }
        return "redirect:/notes";
    }

    // Not silme
    @PostMapping("/notes/delete/{id}")
    public String deleteNote(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        Note note = noteRepository.findById(id).orElse(null);

        if (user != null && note != null && note.getUser().getId().equals(user.getId())) {
            noteRepository.delete(note);
        }
        return "redirect:/notes";
    }
}









