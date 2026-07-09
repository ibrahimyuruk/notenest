package com.notenest.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "checklists")
public class Checklist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 500)
    private String description;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    // 🔹 Grup checklist’leri için opsiyonel ilişki
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id")
    private Group group;

    @OneToMany(mappedBy = "checklist", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ChecklistItem> items = new ArrayList<>();

    public void addItem(ChecklistItem item) {
        if (item == null) return;
        items.add(item);
        item.setChecklist(this);
    }
    public void removeItem(ChecklistItem item) {
        if (item == null) return;
        items.remove(item);
        item.setChecklist(null);
    }

    @Transient
    public long getCompletedCount() { return items.stream().filter(ChecklistItem::isCompleted).count(); }

    // getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public Group getGroup() { return group; }
    public void setGroup(Group group) { this.group = group; }

    public List<ChecklistItem> getItems() { return items; }
    public void setItems(List<ChecklistItem> items) {
        this.items.clear();
        if (items != null) for (ChecklistItem it : items) addItem(it);
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Checklist)) return false;
        Checklist that = (Checklist) o;
        return id != null && Objects.equals(id, that.id);
    }
    @Override public int hashCode() { return 31; }
}
