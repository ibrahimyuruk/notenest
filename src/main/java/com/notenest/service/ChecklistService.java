/*package com.notenest.service;

import com.notenest.model.*;
import com.notenest.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ChecklistService {

    private final ChecklistRepository checklistRepo;
    private final ChecklistItemRepository itemRepo;
    private final GroupRepository groupRepo; // mevcut projende var

    public ChecklistService(ChecklistRepository checklistRepo,
                            ChecklistItemRepository itemRepo,
                            GroupRepository groupRepo) {
        this.checklistRepo = checklistRepo;
        this.itemRepo = itemRepo;
        this.groupRepo = groupRepo;
    }

    public List<Checklist> listByOwner(User owner) {
        return checklistRepo.findByOwner_IdOrderByIdDesc(owner.getId());
    }

    public List<Checklist> listByGroup(Long groupId) {
        return checklistRepo.findByGroup_IdOrderByIdDesc(groupId);
    }

    public Checklist getById(Long id) {
        return checklistRepo.findWithItemsById(id)
                .orElseThrow(() -> new RuntimeException("Checklist bulunamadı"));
    }

    // --- helper: checkbox + hidden=false düzgün hizalama ---
    private boolean nextCompletedFlag(List<String> flags, AtomicInteger cursor) {
        if (flags == null) return false;
        boolean completed = false;
        if (cursor.get() < flags.size()) {
            String v = flags.get(cursor.getAndIncrement());
            if ("true".equalsIgnoreCase(v)) completed = true;
        }
        if (cursor.get() < flags.size()) {
            String maybeSecond = flags.get(cursor.get());
            if ("true".equalsIgnoreCase(maybeSecond)) {
                completed = true;
                cursor.incrementAndGet();
            }
        }
        return completed;
    }

    // ------------ create (kişisel veya grup) ------------
    @Transactional
    public Checklist create(User owner, Long groupId, String title, String description,
                            List<String> itemTexts, List<String> completedFlags) {
        if (title == null || title.trim().isEmpty())
            throw new IllegalArgumentException("Başlık boş olamaz");

        Checklist cl = new Checklist();
        cl.setOwner(owner);
        if (groupId != null) {
            Group group = groupRepo.findById(groupId)
                    .orElseThrow(() -> new RuntimeException("Grup bulunamadı"));
            cl.setGroup(group);
        }
        cl.setTitle(title.trim());
        cl.setDescription(description != null ? description.trim() : null);

        AtomicInteger cur = new AtomicInteger(0);
        if (itemTexts != null) {
            for (String raw : itemTexts) {
                String v = raw == null ? "" : raw.trim();
                if (!v.isEmpty()) {
                    boolean completed = nextCompletedFlag(completedFlags, cur);
                    ChecklistItem it = new ChecklistItem();
                    it.setText(v);
                    it.setCompleted(completed);
                    cl.addItem(it);
                } else {
                    nextCompletedFlag(completedFlags, cur); // hizayı bozma
                }
            }
        }
        return checklistRepo.save(cl);
    }

    // mevcut imzayı çağıran kolaylık (kişisel)
    @Transactional
    public Checklist create(User owner, String title, String description,
                            List<String> itemTexts, List<String> completedFlags) {
        return create(owner, null, title, description, itemTexts, completedFlags);
    }

    // ------------ update ------------
    @Transactional
    public Checklist update(User owner, Long checklistId, String title, String description,
                            List<Long> itemIds, List<String> itemContents, List<String> completedFlags) {
        Checklist cl = getById(checklistId);
        if (!cl.getOwner().getId().equals(owner.getId()))
            throw new RuntimeException("Yetkin yok");

        if (title != null) cl.setTitle(title.trim());
        cl.setDescription(description != null ? description.trim() : null);

        var existing = cl.getItems();
        AtomicInteger cur = new AtomicInteger(0);

        if (itemContents != null) {
            for (int i = 0; i < itemContents.size(); i++) {
                String content = itemContents.get(i) == null ? "" : itemContents.get(i).trim();
                Long id = (itemIds != null && i < itemIds.size()) ? itemIds.get(i) : null;
                boolean completed = nextCompletedFlag(completedFlags, cur);

                if (id == null) {
                    if (!content.isEmpty()) {
                        ChecklistItem ni = new ChecklistItem();
                        ni.setText(content);
                        ni.setCompleted(completed);
                        cl.addItem(ni);
                    }
                } else {
                    ChecklistItem ex = existing.stream()
                            .filter(it -> id.equals(it.getId()))
                            .findFirst().orElse(null);
                    if (ex != null) {
                        if (content.isEmpty()) {
                            cl.removeItem(ex); // orphanRemoval
                        } else {
                            ex.setText(content);
                            ex.setCompleted(completed);
                        }
                    }
                }
            }
        }
        return checklistRepo.save(cl);
    }

    @Transactional
    public void deleteChecklist(User owner, Long checklistId) {
        Checklist cl = getById(checklistId);
        if (!cl.getOwner().getId().equals(owner.getId()))
            throw new RuntimeException("Yetkin yok");
        checklistRepo.delete(cl);
    }

    @Transactional
    public ChecklistItem toggleItem(User owner, Long itemId) {
        ChecklistItem it = itemRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Madde bulunamadı"));
        Checklist cl = it.getChecklist();
        if (!cl.getOwner().getId().equals(owner.getId()))
            throw new RuntimeException("Yetkin yok");
        it.setCompleted(!it.isCompleted());
        return itemRepo.save(it);
    }

    @Transactional
    public void deleteItem(User owner, Long itemId) {
        ChecklistItem it = itemRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Madde bulunamadı"));
        Checklist cl = it.getChecklist();
        if (!cl.getOwner().getId().equals(owner.getId()))
            throw new RuntimeException("Yetkin yok");
        cl.removeItem(it);
        checklistRepo.save(cl);
    }
}
*/
package com.notenest.service;

import com.notenest.model.Checklist;
import com.notenest.model.ChecklistItem;
import com.notenest.model.Group;
import com.notenest.model.User;
import com.notenest.repository.ChecklistItemRepository;
import com.notenest.repository.ChecklistRepository;
import com.notenest.repository.GroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ChecklistService {

    private final ChecklistRepository checklistRepo;
    private final ChecklistItemRepository itemRepo;
    private final GroupRepository groupRepo;

    public ChecklistService(ChecklistRepository checklistRepo,
                            ChecklistItemRepository itemRepo,
                            GroupRepository groupRepo) {
        this.checklistRepo = checklistRepo;
        this.itemRepo = itemRepo;
        this.groupRepo = groupRepo;
    }

    // Kişisel listede grup öğeleri görünmesin
    public List<Checklist> listByOwner(User owner) {
        return checklistRepo.findByOwner_IdAndGroupIsNullOrderByIdDesc(owner.getId());
    }

    // Grup sayfası listesi
    public List<Checklist> listByGroup(Long groupId) {
        return checklistRepo.findByGroup_IdOrderByIdDesc(groupId);
    }

    public Checklist getById(Long id) {
        return checklistRepo.findWithItemsById(id)
                .orElseThrow(() -> new RuntimeException("Checklist bulunamadı"));
    }

    // Yetki: kişisel -> owner; grup -> herhangi üye
    private boolean canModify(Checklist cl, User actor){
        if (cl.getGroup() == null) {
            return cl.getOwner().getId().equals(actor.getId());
        }
        return groupRepo.existsByIdAndMembers_Id(cl.getGroup().getId(), actor.getId());
    }

    // checkbox + hidden=false hizalama
    private boolean nextCompletedFlag(List<String> flags, AtomicInteger cursor) {
        if (flags == null) return false;
        boolean completed = false;
        if (cursor.get() < flags.size()) {
            String v = flags.get(cursor.getAndIncrement());
            if ("true".equalsIgnoreCase(v)) completed = true;
        }
        if (cursor.get() < flags.size()) {
            String maybeSecond = flags.get(cursor.get());
            if ("true".equalsIgnoreCase(maybeSecond)) {
                completed = true;
                cursor.incrementAndGet();
            }
        }
        return completed;
    }

    // ------------ create (kişisel veya grup) ------------
    @Transactional
    public Checklist create(User owner, Long groupId, String title, String description,
                            List<String> itemTexts, List<String> completedFlags) {
        if (title == null || title.trim().isEmpty())
            throw new IllegalArgumentException("Başlık boş olamaz");

        Checklist cl = new Checklist();
        cl.setOwner(owner);

        if (groupId != null) {
            Group group = groupRepo.findById(groupId)
                    .orElseThrow(() -> new RuntimeException("Grup bulunamadı"));
            if (!groupRepo.existsByIdAndMembers_Id(group.getId(), owner.getId()))
                throw new RuntimeException("Yetkin yok");
            cl.setGroup(group);
        }

        cl.setTitle(title.trim());
        cl.setDescription(description != null ? description.trim() : null);

        AtomicInteger cur = new AtomicInteger(0);
        if (itemTexts != null) {
            for (String raw : itemTexts) {
                String v = raw == null ? "" : raw.trim();
                if (!v.isEmpty()) {
                    boolean completed = nextCompletedFlag(completedFlags, cur);
                    ChecklistItem it = new ChecklistItem();
                    it.setText(v);
                    it.setCompleted(completed);
                    cl.addItem(it);
                } else {
                    nextCompletedFlag(completedFlags, cur); // hizayı koru
                }
            }
        }
        return checklistRepo.save(cl);
    }

    // kişisel kısayol
    @Transactional
    public Checklist create(User owner, String title, String description,
                            List<String> itemTexts, List<String> completedFlags) {
        return create(owner, null, title, description, itemTexts, completedFlags);
    }

    // ------------ update ------------
    @Transactional
    public Checklist update(User actor, Long checklistId, String title, String description,
                            List<Long> itemIds, List<String> itemContents, List<String> completedFlags) {
        Checklist cl = getById(checklistId);
        if (!canModify(cl, actor)) throw new RuntimeException("Yetkin yok");

        if (title != null) cl.setTitle(title.trim());
        cl.setDescription(description != null ? description.trim() : null);

        var existing = cl.getItems();
        AtomicInteger cur = new AtomicInteger(0);

        if (itemContents != null) {
            for (int i = 0; i < itemContents.size(); i++) {
                String content = itemContents.get(i) == null ? "" : itemContents.get(i).trim();
                Long id = (itemIds != null && i < itemIds.size()) ? itemIds.get(i) : null;
                boolean completed = nextCompletedFlag(completedFlags, cur);

                if (id == null) {
                    if (!content.isEmpty()) {
                        ChecklistItem ni = new ChecklistItem();
                        ni.setText(content);
                        ni.setCompleted(completed);
                        cl.addItem(ni);
                    }
                } else {
                    ChecklistItem ex = existing.stream()
                            .filter(it -> id.equals(it.getId()))
                            .findFirst().orElse(null);
                    if (ex != null) {
                        if (content.isEmpty()) {
                            cl.removeItem(ex); // orphanRemoval
                        } else {
                            ex.setText(content);
                            ex.setCompleted(completed);
                        }
                    }
                }
            }
        }
        return checklistRepo.save(cl);
    }

    @Transactional
    public void deleteChecklist(User actor, Long checklistId) {
        Checklist cl = getById(checklistId);
        if (!canModify(cl, actor)) throw new RuntimeException("Yetkin yok");
        checklistRepo.delete(cl);
    }

    @Transactional
    public ChecklistItem toggleItem(User actor, Long itemId) {
        ChecklistItem it = itemRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Madde bulunamadı"));
        Checklist cl = it.getChecklist();
        if (!canModify(cl, actor)) throw new RuntimeException("Yetkin yok");
        it.setCompleted(!it.isCompleted());
        return itemRepo.save(it);
    }

    @Transactional
    public void deleteItem(User actor, Long itemId) {
        ChecklistItem it = itemRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Madde bulunamadı"));
        Checklist cl = it.getChecklist();
        if (!canModify(cl, actor)) throw new RuntimeException("Yetkin yok");
        cl.removeItem(it);
        checklistRepo.save(cl);
    }
}
