package com.tripmate.service;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.Destination;
import com.tripmate.entity.RecentlyViewed;
import com.tripmate.entity.StayWishlist;
import com.tripmate.entity.Trip;
import com.tripmate.entity.SavedDestination;
import com.tripmate.repository.DestinationRepository;
import com.tripmate.repository.ExpenseRepository;
import com.tripmate.repository.GroupMemberRepository;
import com.tripmate.repository.NotificationRepository;
import com.tripmate.repository.RecentlyViewedRepository;
import com.tripmate.repository.SavedDestinationRepository;
import com.tripmate.repository.StayWishlistRepository;
import com.tripmate.repository.TripRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {
    private final DestinationRepository destinations;
    private final TripRepository trips;
    private final SavedDestinationRepository savedDestinations;
    private final StayWishlistRepository stayWishlists;
    private final RecentlyViewedRepository recentlyViewed;
    private final NotificationRepository notifications;
    private final GroupMemberRepository groupMembers;
    private final ExpenseRepository expenses;

    public DashboardService(DestinationRepository destinations, TripRepository trips,
            SavedDestinationRepository savedDestinations, StayWishlistRepository stayWishlists,
            RecentlyViewedRepository recentlyViewed, NotificationRepository notifications,
            GroupMemberRepository groupMembers, ExpenseRepository expenses) {
        this.destinations = destinations;
        this.trips = trips;
        this.savedDestinations = savedDestinations;
        this.stayWishlists = stayWishlists;
        this.recentlyViewed = recentlyViewed;
        this.notifications = notifications;
        this.groupMembers = groupMembers;
        this.expenses = expenses;
    }

    public Map<String, Object> dashboard(AppUser user) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("welcomeName", user.getName());
        List<Destination> allPlaces = destinations.findAll();
        List<Destination> recommended = allPlaces.stream()
                .sorted(Comparator.comparingInt(Destination::getPopularity).reversed()
                        .thenComparing(Comparator.comparingDouble(Destination::getRating).reversed()))
                .limit(4).toList();
        result.put("recommendedDestinations", recommended);

        List<Trip> allTrips = trips.findAllByOwnerOrderByCreatedAtDesc(user);
        List<Trip> upcoming = allTrips.stream()
                .filter(trip -> trip.getStartDate() != null && !trip.getStartDate().isBefore(LocalDate.now()))
                .sorted(Comparator.comparing(Trip::getStartDate)).toList();
        result.put("upcomingTrips", upcoming.stream().map(this::tripRow).toList());
        result.put("recentTrips", allTrips.stream().limit(5).map(this::tripRow).toList());
        result.put("tripCount", allTrips.size());

        List<RecentlyViewed> recent = recentlyViewed.findAllByUserOrderByViewedAtDesc(user);
        result.put("recentlyViewed", recent.stream().limit(6).map(RecentlyViewed::getDestination).toList());

        List<StayWishlist> savedStays = stayWishlists.findAllByUserOrderBySavedAtDesc(user);
        result.put("savedAccommodations", savedStays.stream().limit(6).map(item -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getAccommodation().getId());
            row.put("name", item.getAccommodation().getName());
            row.put("type", item.getAccommodation().getType());
            row.put("pricePerNight", item.getAccommodation().getPricePerNight());
            row.put("destinationName", item.getAccommodation().getDestination().getName());
            row.put("savedAt", item.getSavedAt());
            return row;
        }).toList());
        result.put("savedStayCount", savedStays.size());

        List<SavedDestination> savedPlaces = savedDestinations.findAllByUserOrderBySavedAtDesc(user);
        result.put("savedDestinations", savedPlaces.stream().map(SavedDestination::getDestination).toList());
        result.put("savedDestinationCount", savedPlaces.size());

        double plannedBudget = allTrips.stream().mapToDouble(Trip::getBudget).sum();
        double plannedCost = allTrips.stream().mapToDouble(Trip::getEstimatedCost).sum();
        Map<String, Object> budget = new LinkedHashMap<>();
        budget.put("plannedBudget", Math.round(plannedBudget));
        budget.put("plannedEstimated", Math.round(plannedCost));
        budget.put("difference", Math.round(plannedBudget - plannedCost));
        budget.put("loggedExpenseTotal", Math.round(expenses.findAllByUserOrderByCreatedAtDesc(user).stream()
                .filter(row -> "ACTUAL".equals(row.getExpenseType())).mapToDouble(row -> row.getAmount()).sum()));
        budget.put("expenseCount", expenses.findAllByUserOrderByCreatedAtDesc(user).size());
        result.put("budgetSummary", budget);

        List<Long> groupIds = groupMembers.findAllByUserOrEmailIgnoreCase(user, user.getEmail()).stream()
                .map(row -> row.getGroupTrip().getId()).distinct().toList();
        result.put("groupTripCount", groupIds.size());
        result.put("recentReminders", notifications.findAllByUserOrderByCreatedAtDesc(user).stream().limit(5).map(item -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getId());
            row.put("title", item.getTitle());
            row.put("message", item.getMessage());
            row.put("type", item.getType());
            row.put("read", item.isRead());
            row.put("remindAt", item.getRemindAt());
            return row;
        }).toList());
        result.put("unreadReminders", notifications.findByUserIdAndReadFalseOrderByCreatedAtDesc(user.getId()).size());
        result.put("quickLinks", new ArrayList<>(List.of(
                Map.of("label", "Stays", "page", "stays"),
                Map.of("label", "Transport", "page", "transport"),
                Map.of("label", "Budget", "page", "budget"),
                Map.of("label", "Group trips", "page", "groups"),
                Map.of("label", "Readiness", "page", "readiness"),
                Map.of("label", "Assistant", "page", "assistant"))));
        return result;
    }

    private Map<String, Object> tripRow(Trip trip) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", trip.getId());
        row.put("destination", trip.getDestination());
        row.put("days", trip.getDurationDays());
        row.put("travelers", trip.getTravelers());
        row.put("budget", trip.getBudget());
        row.put("estimatedCost", trip.getEstimatedCost());
        row.put("startDate", trip.getStartDate());
        row.put("shareCode", trip.getShareCode());
        return row;
    }
}
