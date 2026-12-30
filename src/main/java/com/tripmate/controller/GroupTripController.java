package com.tripmate.controller;

import com.tripmate.entity.AppUser;
import com.tripmate.service.GroupTripService;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/groups")
public class GroupTripController {
    private final GroupTripService groups;

    public GroupTripController(GroupTripService groups) {
        this.groups = groups;
    }

    @GetMapping
    public List<Map<String, Object>> myGroups(Authentication authentication) {
        return groups.myGroups((AppUser) authentication.getPrincipal());
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody GroupTripService.GroupRequest request, Authentication authentication) {
        return groups.create((AppUser) authentication.getPrincipal(), request);
    }

    @GetMapping("/{id}")
    public Map<String, Object> detail(@PathVariable long id, Authentication authentication) {
        return groups.detail((AppUser) authentication.getPrincipal(), id);
    }

    @PostMapping("/{id}/invite")
    public Map<String, Object> invite(@PathVariable long id, @RequestBody GroupTripService.Participant participant,
            Authentication authentication) {
        return groups.invite((AppUser) authentication.getPrincipal(), id, participant);
    }

    @PostMapping("/{id}/contributions")
    public Map<String, Object> contribute(@PathVariable long id, @RequestBody ContributionRequest request,
            Authentication authentication) {
        return groups.contribute((AppUser) authentication.getPrincipal(), id, request.memberId(), request.amount(),
                request.note());
    }

    @DeleteMapping("/{id}/members/{memberId}")
    public Map<String, Object> removeMember(@PathVariable long id, @PathVariable long memberId,
            Authentication authentication) {
        return groups.removeMember((AppUser) authentication.getPrincipal(), id, memberId);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable long id, Authentication authentication) {
        groups.delete((AppUser) authentication.getPrincipal(), id);
        return Map.of("message", "Group trip deleted.");
    }

    public record ContributionRequest(long memberId, double amount, String note) { }
}
