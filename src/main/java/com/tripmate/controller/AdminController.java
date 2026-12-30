package com.tripmate.controller;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.Attraction;
import com.tripmate.entity.Destination;
import com.tripmate.entity.Review;
import com.tripmate.entity.Trip;
import com.tripmate.repository.AttractionRepository;
import com.tripmate.repository.DestinationRepository;
import com.tripmate.repository.ReviewRepository;
import com.tripmate.repository.SavedDestinationRepository;
import com.tripmate.repository.TripRepository;
import com.tripmate.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.transaction.Transactional;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository users;
    private final DestinationRepository destinations;
    private final TripRepository trips;
    private final SavedDestinationRepository savedDestinations;
    private final AttractionRepository attractions;
    private final ReviewRepository reviews;

    public AdminController(UserRepository users, DestinationRepository destinations, TripRepository trips,
            SavedDestinationRepository savedDestinations, AttractionRepository attractions, ReviewRepository reviews) {
        this.users = users;
        this.destinations = destinations;
        this.trips = trips;
        this.savedDestinations = savedDestinations;
        this.attractions = attractions;
        this.reviews = reviews;
    }

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("users", users.count());
        result.put("destinations", destinations.count());
        result.put("trips", trips.count());
        result.put("savedDestinations", savedDestinations.count());
        result.put("attractions", attractions.count());
        result.put("reviews", reviews.count());
        result.put("recentUsers", users.findAll().stream()
                .sorted((left, right) -> right.getCreatedAt().compareTo(left.getCreatedAt()))
                .limit(6).map(this::userSummary).toList());
        result.put("recentTrips", trips.findAllWithOwnerByOrderByCreatedAtDesc().stream()
                .sorted((left, right) -> right.getCreatedAt().compareTo(left.getCreatedAt()))
                .limit(6).map(this::tripSummary).toList());
        return result;
    }

    @GetMapping("/users")
    public List<Map<String, Object>> allUsers(@RequestParam(required = false) String q) {
        String query = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        return users.findAll().stream()
                .filter(user -> query.isBlank()
                        || user.getName().toLowerCase(Locale.ROOT).contains(query)
                        || user.getEmail().toLowerCase(Locale.ROOT).contains(query))
                .sorted((left, right) -> right.getCreatedAt().compareTo(left.getCreatedAt()))
                .map(this::userSummary).toList();
    }

    @GetMapping("/users/{id}")
    public Map<String, Object> userDetails(@PathVariable long id) {
        AppUser user = findUser(id);
        Map<String, Object> result = new LinkedHashMap<>(userSummary(user));
        result.put("tripCount", trips.findAllByOwnerOrderByCreatedAtDesc(user).size());
        result.put("savedDestinationCount", savedDestinations.findAllByUserOrderBySavedAtDesc(user).size());
        result.put("trips", trips.findAllByOwnerOrderByCreatedAtDesc(user).stream().map(this::tripSummary).toList());
        return result;
    }

    @PatchMapping("/users/{id}/status")
    public Map<String, Object> setUserStatus(@PathVariable long id, @Valid @RequestBody StatusRequest request) {
        AppUser user = findUser(id);
        if ("ROLE_ADMIN".equals(user.getRole())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Administrator status cannot be changed here.");
        }
        user.setAccountStatus(request.active());
        return userSummary(users.save(user));
    }

    @Transactional
    @DeleteMapping("/users/{id}")
    public Map<String, String> deleteUser(@PathVariable long id) {
        AppUser user = findUser(id);
        if ("ROLE_ADMIN".equals(user.getRole())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Administrator accounts cannot be deleted here.");
        }
        trips.findAllByOwnerOrderByCreatedAtDesc(user).forEach(trips::delete);
        savedDestinations.findAllByUserOrderBySavedAtDesc(user).forEach(savedDestinations::delete);
        reviews.findAllByOrderByCreatedAtDesc().stream().filter(review -> review.getUser().getId().equals(id)).forEach(reviews::delete);
        users.delete(user);
        return Map.of("message", "User and private activity deleted.");
    }

    @PostMapping("/destinations")
    public Destination createDestination(@Valid @RequestBody DestinationRequest request) {
        return destinations.save(new Destination(request.name(), request.region(), request.category(), request.description(),
                request.imageUrl(), request.bestTime(), request.estimatedCost(), request.rating(),
                request.hiddenGem(), request.attractions()));
    }

    @PutMapping("/destinations/{id}")
    public Destination updateDestination(@PathVariable long id, @Valid @RequestBody DestinationRequest request) {
        Destination place = destinations.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found."));
        place.update(request.name(), request.region(), request.category(), request.description(), request.imageUrl(),
                request.bestTime(), request.estimatedCost(), request.rating(), request.hiddenGem(), request.attractions());
        return destinations.save(place);
    }

    @DeleteMapping("/destinations/{id}")
    public Map<String, String> deleteDestination(@PathVariable long id) {
        Destination place = destinations.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found."));
        attractions.findAllByDestinationIdOrderByNameAsc(id).forEach(attractions::delete);
        destinations.delete(place);
        return Map.of("message", "Destination deleted.");
    }

    @GetMapping("/attractions")
    public List<Map<String, Object>> allAttractions(@RequestParam(required = false) Long destinationId) {
        return attractions.findAllByOrderByNameAsc().stream()
                .filter(attraction -> destinationId == null || attraction.getDestination().getId().equals(destinationId))
                .map(this::attractionSummary).toList();
    }

    @PostMapping("/attractions")
    public Map<String, Object> createAttraction(@Valid @RequestBody AttractionRequest request) {
        Destination place = destinations.findById(request.destinationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found."));
        return attractionSummary(attractions.save(new Attraction(place, request.name(), request.description(),
                request.imageUrl(), request.entryFee(), request.location(), request.estimatedMinutes())));
    }

    @PutMapping("/attractions/{id}")
    public Map<String, Object> updateAttraction(@PathVariable long id, @Valid @RequestBody AttractionRequest request) {
        Attraction attraction = attractions.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attraction not found."));
        Destination place = destinations.findById(request.destinationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found."));
        attraction.update(place, request.name(), request.description(), request.imageUrl(), request.entryFee(),
                request.location(), request.estimatedMinutes());
        return attractionSummary(attractions.save(attraction));
    }

    @DeleteMapping("/attractions/{id}")
    public Map<String, String> deleteAttraction(@PathVariable long id) {
        Attraction attraction = attractions.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attraction not found."));
        attractions.delete(attraction);
        return Map.of("message", "Attraction deleted.");
    }

    @GetMapping("/trips")
    public List<Map<String, Object>> allTrips() {
        return trips.findAllWithOwnerByOrderByCreatedAtDesc().stream()
                .sorted((left, right) -> right.getCreatedAt().compareTo(left.getCreatedAt()))
                .map(this::tripSummary).toList();
    }

    @GetMapping("/reviews")
    public List<Map<String, Object>> allReviews() {
        return reviews.findAllByOrderByCreatedAtDesc().stream().map(this::reviewSummary).toList();
    }

    @PatchMapping("/reviews/{id}/visibility")
    public Map<String, Object> setReviewVisibility(@PathVariable long id, @Valid @RequestBody StatusRequest request) {
        Review review = reviews.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found."));
        review.setVisible(request.active());
        return reviewSummary(reviews.save(review));
    }

    @DeleteMapping("/reviews/{id}")
    public Map<String, String> deleteReview(@PathVariable long id) {
        Review review = reviews.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found."));
        reviews.delete(review);
        return Map.of("message", "Review deleted.");
    }

    private AppUser findUser(long id) {
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));
    }

    private Map<String, Object> userSummary(AppUser user) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", user.getId());
        result.put("name", user.getName());
        result.put("email", user.getEmail());
        result.put("role", user.getRole());
        result.put("accountStatus", user.isAccountStatus());
        result.put("createdAt", user.getCreatedAt());
        return result;
    }

    private Map<String, Object> tripSummary(Trip trip) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", trip.getId());
        result.put("destination", trip.getDestination());
        result.put("days", trip.getDurationDays());
        result.put("travelers", trip.getTravelers());
        result.put("budget", trip.getBudget());
        result.put("estimatedCost", trip.getEstimatedCost());
        result.put("startDate", trip.getStartDate());
        result.put("createdAt", trip.getCreatedAt());
        result.put("ownerName", trip.getOwner() == null ? "Unknown" : trip.getOwner().getName());
        result.put("ownerEmail", trip.getOwner() == null ? "" : trip.getOwner().getEmail());
        return result;
    }

    private Map<String, Object> attractionSummary(Attraction attraction) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", attraction.getId());
        result.put("destinationId", attraction.getDestination().getId());
        result.put("destinationName", attraction.getDestination().getName());
        result.put("name", attraction.getName());
        result.put("description", attraction.getDescription());
        result.put("imageUrl", attraction.getImageUrl());
        result.put("entryFee", attraction.getEntryFee());
        result.put("location", attraction.getLocation());
        result.put("estimatedMinutes", attraction.getEstimatedMinutes());
        return result;
    }

    private Map<String, Object> reviewSummary(Review review) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", review.getId());
        result.put("rating", review.getRating());
        result.put("comment", review.getComment());
        result.put("visible", review.isVisible());
        result.put("createdAt", review.getCreatedAt());
        result.put("destination", review.getDestination() != null ? review.getDestination().getName()
                : (review.getAccommodation() != null ? review.getAccommodation().getName() : "—"));
        result.put("userName", review.getUser().getName());
        result.put("userEmail", review.getUser().getEmail());
        return result;
    }

    public record StatusRequest(boolean active) { }
    public record DestinationRequest(@NotBlank @Size(max = 120) String name,
            @NotBlank @Size(max = 100) String region, @NotBlank @Size(max = 40) String category,
            @NotBlank @Size(max = 1200) String description, @NotBlank @Size(max = 500) String imageUrl,
            @NotBlank @Size(max = 100) String bestTime, @Min(0) int estimatedCost,
            @DecimalMin("0.0") @DecimalMax("5.0") double rating, boolean hiddenGem,
            @NotBlank @Size(max = 800) String attractions) { }
    public record AttractionRequest(@Min(1) long destinationId, @NotBlank @Size(max = 160) String name,
            @NotBlank @Size(max = 1200) String description, @Size(max = 500) String imageUrl,
            @DecimalMin("0.0") double entryFee, @Size(max = 160) String location,
            @Min(1) @Max(1440) int estimatedMinutes) { }
}
