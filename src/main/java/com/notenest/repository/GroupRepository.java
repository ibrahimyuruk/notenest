/*package com.notenest.repository;

import com.notenest.model.Group;
import com.notenest.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {

    // Kullanıcının üye olduğu gruplar
    @Query("SELECT g FROM Group g JOIN g.members m WHERE m = :user")
    List<Group> findGroupsByMember(@Param("user") User user);

    // Kullanıcının admin olduğu gruplar
    @Query("SELECT g FROM Group g JOIN g.admins a WHERE a = :user")
    List<Group> findGroupsByAdmin(@Param("user") User user);

    // ✅ GroupController'da kullanılan metod
    List<Group> findByMembers_Id(Long userId);

}
*/package com.notenest.repository;

import com.notenest.model.Group;
import com.notenest.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {

    // Kullanıcının üye olduğu gruplar
    @Query("SELECT g FROM Group g JOIN g.members m WHERE m = :user")
    List<Group> findGroupsByMember(@Param("user") User user);

    // Kullanıcının admin olduğu gruplar
    @Query("SELECT g FROM Group g JOIN g.admins a WHERE a = :user")
    List<Group> findGroupsByAdmin(@Param("user") User user);

    // ID ile üyelik listesi
    List<Group> findByMembers_Id(Long userId);

    // Üyelik kontrolü
    boolean existsByIdAndMembers_Id(Long groupId, Long userId);
}
