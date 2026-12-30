package com.tripmate.service;

import com.tripmate.entity.Accommodation;
import com.tripmate.entity.ActivityLog;
import com.tripmate.entity.AppUser;
import com.tripmate.entity.PlatformSetting;
import com.tripmate.entity.Review;
import com.tripmate.entity.Trip;
import com.tripmate.repository.AccommodationRepository;
import com.tripmate.repository.ActivityLogRepository;
import com.tripmate.repository.AttractionRepository;
import com.tripmate.repository.DestinationRepository;
import com.tripmate.repository.GroupTripRepository;
import com.tripmate.repository.PlatformSettingRepository;
import com.tripmate.repository.ReviewRepository;
import com.tripmate.repository.SavedDestinationRepository;
import com.tripmate.repository.StayWishlistRepository;
import com.tripmate.repository.TransportationRepository;
import com.tripmate.repository.TripRepository;
import com.tripmate.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminAnalyticsService {
    private final UserRepository users;
    private final DestinationRepository destinations;
    private final AttractionRepository attractions;
    private final TripRepository trips;
    private final ReviewRepository reviews;
    private final SavedDestinationRepository savedDestinations;
    private final AccommodationRepository accommodations;
    private final StayWishlistRepository stayWishlists;
    private final TransportationRepository transportation;
    private final GroupTripRepository groupTrips;
    private final ActivityLogRepository activities;
    private final PlatformSettingRepository settings;

    public AdminAnalyticsService(UserRepository users, DestinationRepository destinations,
            AttractionRepository attractions, TripRepository trips, ReviewRepository reviews,
            SavedDestinationRepository savedDestinations, AccommodationRepository accommodations,
            StayWishlistRepository stayWishlists, TransportationRepository transportation,
            GroupTripRepository groupTrips, ActivityLogRepository activities, PlatformSettingRepository settings) {
        this.users = users;
        this.destinations = destinations;
        this.attractions = attractions;
        this.trips = trips;
        this.reviews = reviews;
        this.savedDestinations = savedDestinations;
        this.accommodations = accommodations;
        this.stayWishlists = stayWishlists;
        this.transportation = transportation;
        this.groupTrips = groupTrips;
        this.activities = activities;
        this.settings = settings;
    }

    public Map<String, Object> overview() {
        List<AppUser> userList = users.findAll();
        long activeUsers = userList.stream().filter(AppUser::isAccountStatus).count();
        long userCount = userList.stream().filter(user -> "ROLE_USER".equals(user.getRole())).count();
        long adminCount = userList.size() - userCount;
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("users", userList.size());
        result.put("endUsers", userCount);
        result.put("admins", adminCount);
        result.put("activeUsers", activeUsers);
        result.put("destinations", destinations.count());
        result.put("attractions", attractions.count());
        result.put("trips", trips.count());
        result.put("reviews", reviews.count());
        result.put("savedDestinations", savedDestinations.count());
        result.put("accommodations", accommodations.count());
        result.put("approvedAccommodations", accommodations.countByStatus(Accommodation.STATUS_APPROVED));
        result.put("pendingAccommodations", accommodations.countByStatus(Accommodation.STATUS_PENDING));
        result.put("rejectedAccommodations", accommodations.countByStatus(Accommodation.STATUS_REJECTED));
        result.put("stayWishlists", stayWishlists.count());
        result.put("transportOptions", transportation.count());
        result.put("groupTrips", groupTrips.count());
        result.put("recentActivities", activities.findTop20ByOrderByCreatedAtDesc().stream().map(this::activityRow).toList());
        result.put("recentUsers", userList.stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())).limit(6).map(this::userRow).toList());
        result.put("recentTrips", trips.findAllWithOwnerByOrderByCreatedAtDesc().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())).limit(6).map(this::tripRow).toList());
        result.put("accommodationTypes", accommodationTypeBreakdown());
        return result;
    }

    private Map<String, Object> accommodationTypeBreakdown() {
        Map<String, Object> breakdown = new LinkedHashMap<>();
        for (String type : StayService.TYPES) {
            long count = accommodations.findAllByOrderByCreatedAtDesc().stream()
                    .filter(stay -> StayService.normalizeType(stay.getType()).equals(StayService.normalizeType(type)))
                    .count();
            breakdown.put(type, count);
        }
        return breakdown;
    }

    public Map<String, Object> reports() {
        Map<String, Object> result = new LinkedHashMap<>();
        List<AppUser> userList = users.findAll();
        Map<String, Long> registrations = new TreeMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 13; i >= 0; i--) {
            registrations.put(today.minusDays(i).toString(), 0L);
        }
        for (AppUser user : userList) {
            String day = user.getCreatedAt().toLocalDate().toString();
            if (registrations.containsKey(day)) registrations.merge(day, 1L, Long::sum);
        }
        result.put("registrationsLast14Days", registrations);
        Map<String, Long> tripDestinations = new LinkedHashMap<>();
        for (Trip trip : trips.findAllWithOwnerByOrderByCreatedAtDesc()) {
            tripDestinations.merge(trip.getDestination(), 1L, Long::sum);
        }
        result.put("tripsByDestination", tripDestinations);
        Map<String, Long> reviewRatings = new LinkedHashMap<>();
        for (int star = 1; star <= 5; star++) reviewRatings.put(star + " stars", 0L);
        for (Review review : reviews.findAll()) {
            reviewRatings.merge(review.getRating() + " stars", 1L, Long::sum);
        }
        result.put("reviewsByRating", reviewRatings);
        double averageRating = reviews.findAll().stream().mapToInt(Review::getRating).average().orElse(0);
        result.put("averageReviewRating", Math.round(averageRating * 10.0) / 10.0);
        result.put("totalTrips", trips.count());
        result.put("averageTravelersPerTrip", trips.findAll().stream().mapToInt(Trip::getTravelers).average().orElse(0));
        result.put("averageTripBudget", Math.round(trips.findAll().stream().mapToDouble(Trip::getBudget).average().orElse(0)));
        result.put("totalPlannedBudget", Math.round(trips.findAll().stream().mapToDouble(Trip::getBudget).sum()));
        result.put("totalEstimatedCost", Math.round(trips.findAll().stream().mapToDouble(Trip::getEstimatedCost).sum()));
        return result;
    }

    public List<PlatformSetting> listSettings() {
        ensureDefaults();
        return settings.findAll();
    }

    @Transactional
    public PlatformSetting updateSetting(String key, String value) {
        if (key == null || key.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Setting key is required.");
        }
        PlatformSetting setting = settings.findBySettingKeyIgnoreCase(key)
                .orElseGet(() -> new PlatformSetting(key.trim(), "", ""));
        setting.setSettingValue(value == null ? "" : value);
        return settings.save(setting);
    }

    private void ensureDefaults() {
        if (settings.count() > 0) return;
        settings.save(new PlatformSetting("SITE_NAME", "TripMate AI", "Platform display name"));
        settings.save(new PlatformSetting("CURRENCY", "INR", "Default currency for estimates"));
        settings.save(new PlatformSetting("SUPPORT_EMAIL", "support@tripmate.ai", "Support contact email"));
        settings.save(new PlatformSetting("REGISTRATION_OPEN", "true", "Allow new user registrations"));
        settings.save(new PlatformSetting("DEFAULT_BUDGET_PER_DAY", "2500", "Default daily budget estimate (INR)"));
    }

    public boolean registrationOpen() {
        return settings.findBySettingKeyIgnoreCase("REGISTRATION_OPEN")
                .map(setting -> !"false".equalsIgnoreCase(setting.getSettingValue().trim()))
                .orElse(true);
    }

    public Map<String, Object> activityRow(ActivityLog log) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", log.getId());
        row.put("actorName", log.getActorName());
        row.put("action", log.getAction());
        row.put("detail", log.getDetail());
        row.put("createdAt", log.getCreatedAt());
        return row;
    }

    public Map<String, Object> userRow(AppUser user) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", user.getId());
        row.put("name", user.getName());
        row.put("email", user.getEmail());
        row.put("role", user.getRole());
        row.put("accountStatus", user.isAccountStatus());
        row.put("createdAt", user.getCreatedAt());
        return row;
    }

    public Map<String, Object> tripRow(Trip trip) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", trip.getId());
        row.put("destination", trip.getDestination());
        row.put("days", trip.getDurationDays());
        row.put("travelers", trip.getTravelers());
        row.put("budget", trip.getBudget());
        row.put("estimatedCost", trip.getEstimatedCost());
        row.put("startDate", trip.getStartDate());
        row.put("createdAt", trip.getCreatedAt());
        row.put("ownerName", trip.getOwner() == null ? "Unknown" : trip.getOwner().getName());
        row.put("ownerEmail", trip.getOwner() == null ? "" : trip.getOwner().getEmail());
        return row;
    }

    public List<Map<String, Object>> activities() {
        return activities.findAllByOrderByCreatedAtDesc().stream().limit(100).map(this::activityRow).toList();
    }

    public Map<String, Object> newActivity(String actor, String action, String detail) {
        ActivityLog log = activities.save(new ActivityLog(null, actor, action, detail));
        return activityRow(log);
    }
}
