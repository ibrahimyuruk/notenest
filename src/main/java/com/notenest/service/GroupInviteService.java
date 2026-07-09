/*package com.notenest.service;

import com.notenest.model.Group;
import com.notenest.model.GroupInvite;
import com.notenest.model.User;
import com.notenest.repository.GroupInviteRepository;
import com.notenest.repository.GroupRepository;
import com.notenest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GroupInviteService {

    private final GroupInviteRepository inviteRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${app.base-url}")
    private String baseUrl;

    public GroupInviteService(GroupInviteRepository inviteRepository,
                              GroupRepository groupRepository,
                              UserRepository userRepository,
                              EmailService emailService) {
        this.inviteRepository = inviteRepository;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    // ✅ Davet gönder
    public GroupInvite sendInvite(Long groupId, String invitedEmail, User invitedBy) {
        Group group = groupRepository.findById(groupId).orElseThrow();

        GroupInvite invite = new GroupInvite();
        invite.setGroup(group);
        invite.setInvitedBy(invitedBy);
        invite.setInvitedEmail(invitedEmail);
        invite.setStatus(GroupInvite.InviteStatus.PENDING);

        GroupInvite savedInvite = inviteRepository.save(invite);

        // Link: kullanıcı kayıtlı değilse register, kayıtlı ise direk katılım
        String inviteLink = baseUrl + "/group-invite/" + savedInvite.getId();
        emailService.sendInviteEmail(invitedEmail, group.getName(), inviteLink);

        return savedInvite;
    }

    // ✅ Kullanıcının bekleyen davetleri
    public List<GroupInvite> getPendingInvites(String email) {
        return inviteRepository.findByInvitedEmailAndStatus(email, GroupInvite.InviteStatus.PENDING);
    }

    // ✅ Daveti kabul et
    public void acceptInvite(Long inviteId) {
        GroupInvite invite = inviteRepository.findById(inviteId).orElseThrow();
        invite.setStatus(GroupInvite.InviteStatus.ACCEPTED);
        inviteRepository.save(invite);

        User user = userRepository.findByEmail(invite.getInvitedEmail()).orElseThrow();
        invite.getGroup().addMember(user);
        groupRepository.save(invite.getGroup());
    }

    // ✅ Daveti reddet
    public void rejectInvite(Long inviteId) {
        GroupInvite invite = inviteRepository.findById(inviteId).orElseThrow();
        invite.setStatus(GroupInvite.InviteStatus.REJECTED);
        inviteRepository.save(invite);
    }
}
*/
/*
package com.notenest.service;

import com.notenest.model.Group;
import com.notenest.model.GroupInvite;
import com.notenest.model.User;
import com.notenest.repository.GroupInviteRepository;
import com.notenest.repository.GroupRepository;
import com.notenest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GroupInviteService {

    private final GroupInviteRepository inviteRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${app.base-url}")
    private String baseUrl;

    public GroupInviteService(GroupInviteRepository inviteRepository,
                              GroupRepository groupRepository,
                              UserRepository userRepository,
                              EmailService emailService) {
        this.inviteRepository = inviteRepository;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    // ✅ Davet gönder
    public GroupInvite sendInvite(Long groupId, String invitedEmail, User invitedBy) {
        Group group = groupRepository.findById(groupId).orElseThrow();

        GroupInvite invite = new GroupInvite();
        invite.setGroup(group);
        invite.setInvitedBy(invitedBy);
        invite.setInvitedEmail(invitedEmail);
        invite.setStatus(GroupInvite.InviteStatus.PENDING);

        GroupInvite savedInvite = inviteRepository.save(invite);

        // ✅ Link: kullanıcı kayıtlı değilse register, kayıtlı ise direk katılım
        String inviteLink = baseUrl + "/groups/invite/" + savedInvite.getId() + "?email=" + invitedEmail;
        emailService.sendInviteEmail(invitedEmail, group.getName(), inviteLink);

        return savedInvite;
    }

    // ✅ Kullanıcının bekleyen davetleri
    public List<GroupInvite> getPendingInvites(String email) {
        return inviteRepository.findByInvitedEmailAndStatus(email, GroupInvite.InviteStatus.PENDING);
    }

    // ✅ Daveti kabul et
    public void acceptInvite(Long inviteId) {
        GroupInvite invite = inviteRepository.findById(inviteId).orElseThrow();
        invite.setStatus(GroupInvite.InviteStatus.ACCEPTED);
        inviteRepository.save(invite);

        User user = userRepository.findByEmail(invite.getInvitedEmail()).orElseThrow();
        invite.getGroup().addMember(user);
        groupRepository.save(invite.getGroup());
    }

    // ✅ Daveti reddet
    public void rejectInvite(Long inviteId) {
        GroupInvite invite = inviteRepository.findById(inviteId).orElseThrow();
        invite.setStatus(GroupInvite.InviteStatus.REJECTED);
        inviteRepository.save(invite);
    }
}
*/
package com.notenest.service;

import com.notenest.model.Group;
import com.notenest.model.GroupInvite;
import com.notenest.model.User;
import com.notenest.repository.GroupInviteRepository;
import com.notenest.repository.GroupRepository;
import com.notenest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class GroupInviteService {

    private final GroupInviteRepository inviteRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${app.base-url}")
    private String baseUrl;

    public GroupInviteService(GroupInviteRepository inviteRepository,
                              GroupRepository groupRepository,
                              UserRepository userRepository,
                              EmailService emailService) {
        this.inviteRepository = inviteRepository;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    // ✅ Davet gönder
    public GroupInvite sendInvite(Long groupId, String invitedEmail, User invitedBy) {
        Group group = groupRepository.findById(groupId).orElseThrow();

        GroupInvite invite = new GroupInvite();
        invite.setGroup(group);
        invite.setInvitedBy(invitedBy);
        invite.setInvitedEmail(invitedEmail);
        invite.setStatus(GroupInvite.InviteStatus.PENDING);

        GroupInvite savedInvite = inviteRepository.save(invite);

        // ✅ Link: controller /groups/invite/{groupId} bekliyor → groupId ile üret
        String inviteLink = baseUrl + "/groups/invite/" + groupId
                + "?email=" + URLEncoder.encode(invitedEmail.trim(), StandardCharsets.UTF_8);
        emailService.sendInviteEmail(invitedEmail, group.getName(), inviteLink);

        return savedInvite;
    }

    // ✅ Kullanıcının bekleyen davetleri
    public List<GroupInvite> getPendingInvites(String email) {
        return inviteRepository.findByInvitedEmailAndStatus(email, GroupInvite.InviteStatus.PENDING);
    }

    // ✅ Daveti kabul et
    public void acceptInvite(Long inviteId) {
        GroupInvite invite = inviteRepository.findById(inviteId).orElseThrow();
        invite.setStatus(GroupInvite.InviteStatus.ACCEPTED);
        inviteRepository.save(invite);

        User user = userRepository.findByEmail(invite.getInvitedEmail()).orElseThrow();
        invite.getGroup().addMember(user);
        groupRepository.save(invite.getGroup());
    }

    // ✅ Daveti reddet
    public void rejectInvite(Long inviteId) {
        GroupInvite invite = inviteRepository.findById(inviteId).orElseThrow();
        invite.setStatus(GroupInvite.InviteStatus.REJECTED);
        inviteRepository.save(invite);
    }
}
