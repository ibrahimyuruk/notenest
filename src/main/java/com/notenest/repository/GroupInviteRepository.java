package com.notenest.repository;

import com.notenest.model.GroupInvite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GroupInviteRepository extends JpaRepository<GroupInvite, Long> {
    List<GroupInvite> findByInvitedEmailAndStatus(String email, GroupInvite.InviteStatus status);
}
