package com.tripmate.repository;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.GroupMember;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    @EntityGraph(attributePaths = "user")
    List<GroupMember> findByGroupTripIdOrderByRoleAscIdAsc(Long groupTripId);

    Optional<GroupMember> findByGroupTripIdAndEmailIgnoreCase(Long groupTripId, String email);

    List<GroupMember> findAllByUserOrEmailIgnoreCase(AppUser user, String email);
}
