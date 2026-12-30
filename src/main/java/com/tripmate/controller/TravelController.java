package com.tripmate.controller;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.Destination;
import com.tripmate.entity.Trip;
import com.tripmate.entity.Review;
import com.tripmate.repository.ReviewRepository;
import com.tripmate.service.AssistantService;
import com.tripmate.service.TravelService;
import com.tripmate.service.TravelService.BudgetRequest;
import com.tripmate.service.TravelService.PlanRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TravelController {
    private final TravelService travel;
    private final ReviewRepository reviews;
    private final AssistantService assistant;

    public TravelController(TravelService travel, ReviewRepository reviews, AssistantService assistant) {
        this.travel = travel;
        this.reviews = reviews;
        this.assistant = assistant;
    }

    @GetMapping("/destinations")
    public List<Destination> destinations(@RequestParam(required = false) String q,
            @RequestParam(required = false) String category, @RequestParam(required = false) Integer budget,
            @RequestParam(required = false) Boolean hidden) {
        return travel.destinations(q, category, budget, hidden);
    }

    @GetMapping("/destinations/{id}")
    public Destination destination(@PathVariable long id, Authentication authentication) {
        Destination place = travel.destination(id);
        if (authentication != null && authentication.getPrincipal() instanceof AppUser user) {
            travel.recordView(user, id);
        }
        return place;
    }

    @GetMapping("/destinations/{id}/attractions")
    public List<Map<String, Object>> attractions(@PathVariable long id) { return travel.attractions(id); }

    @PostMapping("/plan")
    public Map<String, Object> plan(@Valid @RequestBody PlanRequest request) { return travel.plan(request); }

    @PostMapping("/budget")
    public Map<String, Object> budget(@Valid @RequestBody BudgetRequest request) { return travel.budget(request); }

    @PostMapping("/chat")
    public Map<String, Object> chat(@Valid @RequestBody ChatRequest request, Authentication authentication) {
        AppUser user = authentication != null && authentication.getPrincipal() instanceof AppUser principal
                ? principal : null;
        return assistant.chat(user, request.message(), "default");
    }

    @GetMapping("/destinations/{id}/reviews")
    public List<Map<String, Object>> destinationReviews(@PathVariable long id) {
        return reviews.findAllByDestinationIdAndVisibleTrueOrderByCreatedAtDesc(id).stream().map(review -> Map.<String, Object>of(
                "id", review.getId(), "rating", review.getRating(), "comment", review.getComment(),
                "createdAt", review.getCreatedAt(), "userName", review.getUser().getName())).toList();
    }

    @PostMapping("/reviews")
    public Map<String, Object> submitReview(@Valid @RequestBody ReviewRequest request, Authentication authentication) {
        Destination place = travel.destination(request.destinationId());
        AppUser user = (AppUser) authentication.getPrincipal();
        Review review = reviews.findByUserAndDestinationId(user, request.destinationId())
                .map(existing -> existing)
                .orElseGet(() -> new Review(user, place, request.rating(), request.comment().trim()));
        if (review.getId() != null) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                    "You have already reviewed this destination.");
        }
        review = reviews.save(review);
        return Map.of("id", review.getId(), "rating", review.getRating(), "comment", review.getComment(),
                "destination", place.getName(), "visible", review.isVisible());
    }

    @GetMapping("/checklist/{category}")
    public Map<String, Object> checklist(@PathVariable String category) { return travel.checklist(category); }

    @GetMapping("/weather")
    public Map<String, Object> weather(@RequestParam String destination) { return travel.weather(destination); }

    @GetMapping("/compare")
    public Map<String, Object> compare(@RequestParam long left, @RequestParam long right) { return travel.compare(left, right); }

    @GetMapping("/trips/shared/{shareCode}")
    public Map<String, Object> sharedTrip(@PathVariable String shareCode) { return travel.sharedTrip(shareCode); }

    @GetMapping("/trips")
    public List<Map<String, Object>> trips(Authentication authentication) {
        return travel.trips((AppUser) authentication.getPrincipal()).stream().map(this::tripSummary).toList();
    }

    @PostMapping("/trips")
    public Map<String, Object> saveTrip(@Valid @RequestBody PlanRequest request, Authentication authentication) {
        Trip saved = travel.saveTrip((AppUser) authentication.getPrincipal(), request);
        Map<String, Object> response = new LinkedHashMap<>(travel.plan(request));
        response.put("id", saved.getId());
        response.put("shareCode", saved.getShareCode());
        response.put("shareUrl", "/api/trips/shared/" + saved.getShareCode());
        return response;
    }

    @PutMapping("/trips/{id}")
    public Map<String, Object> updateTrip(@PathVariable long id, @Valid @RequestBody PlanRequest request,
            Authentication authentication) {
        Trip updated = travel.updateTrip((AppUser) authentication.getPrincipal(), id, request);
        Map<String, Object> response = new LinkedHashMap<>(travel.plan(request));
        response.put("id", updated.getId());
        response.put("shareCode", updated.getShareCode());
        response.put("shareUrl", "/api/trips/shared/" + updated.getShareCode());
        return response;
    }

    @DeleteMapping("/trips/{id}")
    public Map<String, String> deleteTrip(@PathVariable long id, Authentication authentication) {
        travel.deleteTrip((AppUser) authentication.getPrincipal(), id);
        return Map.of("message", "Trip deleted.");
    }

    @GetMapping("/wishlist")
    public List<Destination> wishlist(Authentication authentication) {
        return travel.wishlist((AppUser) authentication.getPrincipal());
    }

    @PostMapping("/wishlist/{destinationId}")
    public Destination saveDestination(@PathVariable long destinationId, Authentication authentication) {
        return travel.saveDestination((AppUser) authentication.getPrincipal(), destinationId);
    }

    @DeleteMapping("/wishlist/{destinationId}")
    public Map<String, String> removeDestination(@PathVariable long destinationId, Authentication authentication) {
        travel.removeDestination((AppUser) authentication.getPrincipal(), destinationId);
        return Map.of("message", "Destination removed from your wishlist.");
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
        result.put("shareCode", trip.getShareCode());
        result.put("createdAt", trip.getCreatedAt());
        return result;
    }

    public record ChatRequest(@NotBlank String message) { }
    public record ReviewRequest(@jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(5) int rating,
            @jakarta.validation.constraints.Min(1) long destinationId,
            @NotBlank @jakarta.validation.constraints.Size(max = 1200) String comment) { }
}
