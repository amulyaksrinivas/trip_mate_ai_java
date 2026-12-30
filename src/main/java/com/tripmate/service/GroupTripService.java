package com.tripmate.service;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.ExpenseContribution;
import com.tripmate.entity.GroupMember;
import com.tripmate.entity.GroupTrip;
import com.tripmate.repository.GroupMemberRepository;
import com.tripmate.repository.GroupTripRepository;
import com.tripmate.repository.ExpenseContributionRepository;
import com.tripmate.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GroupTripService {
    private final GroupTripRepository groupTrips;
    private final GroupMemberRepository members;
    private final ExpenseContributionRepository contributions;
    private final UserRepository users;
    private final ActivityService activity;

    public GroupTripService(GroupTripRepository groupTrips, GroupMemberRepository members,
            ExpenseContributionRepository contributions, UserRepository users, ActivityService activity) {
        this.groupTrips = groupTrips;
        this.members = members;
        this.contributions = contributions;
        this.users = users;
        this.activity = activity;
    }

    public List<Map<String, Object>> myGroups(AppUser user) {
        List<GroupMember> memberRows = members.findAllByUserOrEmailIgnoreCase(user, user.getEmail());
        Map<Long, GroupTrip> grouped = new LinkedHashMap<>();
        for (GroupMember row : memberRows) {
            grouped.putIfAbsent(row.getGroupTrip().getId(), row.getGroupTrip());
        }
        for (GroupTrip trip : groupTrips.findAllByOwnerOrderByCreatedAtDesc(user)) {
            grouped.putIfAbsent(trip.getId(), trip);
        }
        return grouped.values().stream().map(trip -> summary(trip, user)).toList();
    }

    @Transactional
    public Map<String, Object> create(AppUser user, GroupRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Group trip name is required.");
        }
        String shareCode = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        GroupTrip trip = groupTrips.save(new GroupTrip(user, request.name().trim(),
                request.destination() == null ? "" : request.destination().trim(), request.startDate(),
                request.endDate(), Math.max(0, request.totalBudget()), shareCode, request.notes()));
        members.save(new GroupMember(trip, user, user.getName(), user.getEmail(), GroupMember.ROLE_OWNER,
                GroupMember.STATUS_ACTIVE));
        if (request.participants() != null) {
            for (Participant participant : request.participants()) inviteInternal(trip, participant);
        }
        activity.log(user, "GROUP_CREATED", "Created group trip " + trip.getName());
        return detail(user, trip.getId());
    }

    @Transactional
    public Map<String, Object> invite(AppUser user, long tripId, Participant participant) {
        GroupTrip trip = requireOwnerOrMember(user, tripId);
        inviteInternal(trip, participant);
        return detail(user, tripId);
    }

    private void inviteInternal(GroupTrip trip, Participant participant) {
        String email = participant.email() == null ? null : participant.email().trim().toLowerCase(Locale.ROOT);
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Participant email is required.");
        }
        if (members.findByGroupTripIdAndEmailIgnoreCase(trip.getId(), email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This participant is already invited.");
        }
        AppUser existing = users.findByEmailIgnoreCase(email).orElse(null);
        String name = participant.name() == null || participant.name().isBlank()
                ? (existing != null ? existing.getName() : email) : participant.name().trim();
        members.save(new GroupMember(trip, existing, name, email, GroupMember.ROLE_MEMBER,
                existing != null ? GroupMember.STATUS_ACTIVE : GroupMember.STATUS_INVITED));
    }

    public Map<String, Object> detail(AppUser user, long tripId) {
        GroupTrip trip = requireOwnerOrMember(user, tripId);
        Map<String, Object> result = summary(trip, user);
        List<Map<String, Object>> memberRows = new ArrayList<>();
        Map<Long, Double> contributed = new LinkedHashMap<>();
        for (ExpenseContribution contribution : contributions.findByGroupTripIdOrderByPaidAtDesc(tripId)) {
            contributed.merge(contribution.getMember().getId(), contribution.getAmount(), Double::sum);
        }
        List<GroupMember> memberList = members.findByGroupTripIdOrderByRoleAscIdAsc(tripId);
        double totalContribution = 0;
        for (GroupMember member : memberList) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", member.getId());
            row.put("name", member.getName());
            row.put("email", member.getEmail());
            row.put("role", member.getRole());
            row.put("status", member.getStatus());
            row.put("joinedAt", member.getJoinedAt());
            double amount = contributed.getOrDefault(member.getId(), 0.0);
            totalContribution += amount;
            row.put("contribution", Math.round(amount));
            memberRows.add(row);
        }
        int activeMembers = (int) memberList.stream().filter(m -> GroupMember.STATUS_ACTIVE.equals(m.getStatus())).count();
        double share = activeMembers > 0 ? totalContribution / activeMembers : 0;
        for (Map<String, Object> row : memberRows) {
            double amount = ((Number) row.get("contribution")).doubleValue();
            double balance = amount - share;
            row.put("share", Math.round(share));
            row.put("balance", Math.round(balance));
        }
        result.put("members", memberRows);
        result.put("totalContribution", Math.round(totalContribution));
        result.put("activeMembers", activeMembers);
        result.put("perPersonShare", Math.round(share));
        result.put("remainingBudget", Math.round(trip.getTotalBudget() - totalContribution));
        List<Map<String, Object>> contributionRows = new ArrayList<>();
        for (ExpenseContribution c : contributions.findByGroupTripIdOrderByPaidAtDesc(tripId)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", c.getId());
            row.put("memberId", c.getMember().getId());
            row.put("memberName", c.getMember().getName());
            row.put("amount", c.getAmount());
            row.put("note", c.getNote());
            row.put("paidAt", c.getPaidAt());
            contributionRows.add(row);
        }
        result.put("contributions", contributionRows);
        result.put("canManage", trip.getOwner().getId().equals(user.getId()));
        return result;
    }

    @Transactional
    public Map<String, Object> contribute(AppUser user, long tripId, long memberId, double amount, String note) {
        GroupTrip trip = requireOwnerOrMember(user, tripId);
        if (amount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contribution amount must be positive.");
        }
        GroupMember member = members.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group member not found."));
        if (!member.getGroupTrip().getId().equals(tripId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This member does not belong to the group.");
        }
        contributions.save(new ExpenseContribution(trip, member, amount, note));
        return detail(user, tripId);
    }

    @Transactional
    public Map<String, Object> removeMember(AppUser user, long tripId, long memberId) {
        GroupTrip trip = requireOwnerOrMember(user, tripId);
        if (!trip.getOwner().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the trip owner can remove members.");
        }
        GroupMember member = members.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group member not found."));
        if (!member.getGroupTrip().getId().equals(tripId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This member does not belong to the group.");
        }
        if (GroupMember.ROLE_OWNER.equals(member.getRole())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The trip owner cannot be removed.");
        }
        members.delete(member);
        return detail(user, tripId);
    }

    @Transactional
    public void delete(AppUser user, long tripId) {
        GroupTrip trip = requireOwnerOrMember(user, tripId);
        if (!trip.getOwner().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the trip owner can delete this group trip.");
        }
        groupTrips.delete(trip);
        activity.log(user, "GROUP_DELETED", "Deleted group trip " + trip.getName());
    }

    public Map<String, Object> summary(GroupTrip trip, AppUser user) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", trip.getId());
        row.put("name", trip.getName());
        row.put("destination", trip.getDestination());
        row.put("startDate", trip.getStartDate());
        row.put("endDate", trip.getEndDate());
        row.put("totalBudget", trip.getTotalBudget());
        row.put("shareCode", trip.getShareCode());
        row.put("notes", trip.getNotes());
        row.put("ownerName", trip.getOwner().getName());
        row.put("ownerId", trip.getOwner().getId());
        row.put("createdAt", trip.getCreatedAt());
        return row;
    }

    private GroupTrip requireOwnerOrMember(AppUser user, long tripId) {
        GroupTrip trip = groupTrips.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group trip not found."));
        boolean owner = trip.getOwner().getId().equals(user.getId());
        boolean member = members.findAllByUserOrEmailIgnoreCase(user, user.getEmail()).stream()
                .anyMatch(row -> row.getGroupTrip().getId().equals(tripId));
        if (!owner && !member) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this group trip.");
        }
        return trip;
    }

    public record GroupRequest(String name, String destination, LocalDate startDate, LocalDate endDate,
            double totalBudget, String notes, List<Participant> participants) { }

    public record Participant(String name, String email) { }
}
