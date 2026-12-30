package com.tripmate.controller;

import com.tripmate.entity.AppUser;
import com.tripmate.service.StayService;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class StayController {
    private final StayService stays;

    public StayController(StayService stays) {
        this.stays = stays;
    }

    @GetMapping("/stays")
    public List<Map<String, Object>> search(
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam(required = false) Integer guests,
            @RequestParam(required = false) Integer rooms,
            @RequestParam(required = false) Integer nights,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Double minStar,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) String amenities,
            @RequestParam(required = false, defaultValue = "false") boolean onlyAvailable,
            @RequestParam(required = false) String sort) {
        return stays.search(new StayService.StaySearch(destination, checkIn, checkOut, guests, rooms, nights, type,
                minPrice, maxPrice, minStar, minRating, amenities, onlyAvailable, sort));
    }

    @GetMapping("/stays/types")
    public List<String> types() {
        return StayService.TYPES;
    }

    @GetMapping("/stays/{id}")
    public Map<String, Object> detail(@PathVariable long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam(required = false) Integer guests,
            @RequestParam(required = false) Integer rooms,
            @RequestParam(required = false) Integer nights,
            Authentication authentication) {
        StayService.StaySearch search = new StayService.StaySearch(null, checkIn, checkOut, guests, rooms, nights,
                null, null, null, null, null, null, false, null);
        Map<String, Object> detail = stays.detail(id, search, false);
        if (authentication != null && authentication.getPrincipal() instanceof AppUser user) {
            detail.put("saved", stays.isSaved(user, id));
        } else {
            detail.put("saved", false);
        }
        return detail;
    }

    @GetMapping("/stays/recommend")
    public List<Map<String, Object>> recommend(@RequestParam(required = false) Long destinationId,
            @RequestParam(required = false) Double budget,
            @RequestParam(required = false) Integer travelers,
            @RequestParam(required = false) Integer rooms,
            @RequestParam(required = false) Integer nights,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String amenities,
            @RequestParam(required = false) Double minRating) {
        return stays.recommend(destinationId, budget, travelers, rooms, nights, type, amenities, minRating);
    }

    @GetMapping("/stays/compare")
    public Map<String, Object> compare(@RequestParam String ids,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam(required = false) Integer guests,
            @RequestParam(required = false) Integer rooms) {
        List<Long> stayIds = java.util.Arrays.stream(ids.split(",")).map(String::trim)
                .filter(value -> !value.isBlank())
                .map(value -> {
                    try {
                        return Long.parseLong(value);
                    } catch (NumberFormatException exception) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comparison ids must be numbers.");
                    }
                }).toList();
        StayService.StaySearch search = new StayService.StaySearch(null, checkIn, checkOut, guests, rooms, null,
                null, null, null, null, null, null, false, null);
        return stays.compare(stayIds, search);
    }

    @PostMapping("/stays/{id}/reviews")
    public Map<String, Object> review(@PathVariable long id, @RequestBody StayReviewRequest request,
            Authentication authentication) {
        AppUser user = (AppUser) authentication.getPrincipal();
        if (request.rating() < 1 || request.rating() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5.");
        }
        if (request.comment() == null || request.comment().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please write a short review.");
        }
        return stays.submitReview(user, id, request.rating(), request.comment());
    }

    @GetMapping("/stay-wishlist")
    public List<Map<String, Object>> wishlist(Authentication authentication) {
        return stays.wishlist((AppUser) authentication.getPrincipal());
    }

    @PostMapping("/stay-wishlist/{stayId}")
    public Map<String, Object> save(@PathVariable long stayId, Authentication authentication) {
        return stays.addToWishlist((AppUser) authentication.getPrincipal(), stayId);
    }

    @DeleteMapping("/stay-wishlist/{stayId}")
    public Map<String, String> remove(@PathVariable long stayId, Authentication authentication) {
        stays.removeFromWishlist((AppUser) authentication.getPrincipal(), stayId);
        return Map.of("message", "Stay removed from your wishlist.");
    }

    @GetMapping("/stays/{id}/availability")
    public Map<String, Object> availability(@PathVariable long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {
        Map<String, Object> detail = stays.detail(id, new StayService.StaySearch(null, checkIn, checkOut, null,
                null, null, null, null, null, null, null, null, false, null), false);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("stayId", id);
        result.put("checkIn", checkIn);
        result.put("checkOut", checkOut);
        result.put("available", detail.get("available"));
        result.put("availableRooms", detail.get("availableRooms"));
        result.put("rooms", detail.get("rooms"));
        return result;
    }

    @PostMapping("/stays/{id}/bookings")
    public Map<String, Object> createBooking(@PathVariable long id, @RequestBody StayService.BookingRequest request,
            Authentication authentication) {
        return stays.createBooking((AppUser) authentication.getPrincipal(), id, request);
    }

    @GetMapping("/bookings")
    public List<Map<String, Object>> myBookings(Authentication authentication) {
        return stays.myBookings((AppUser) authentication.getPrincipal());
    }

    @PostMapping("/bookings/{id}/cancel")
    public Map<String, Object> cancelBooking(@PathVariable long id, Authentication authentication) {
        return stays.cancelBooking((AppUser) authentication.getPrincipal(), id);
    }

    public record StayReviewRequest(int rating, String comment) { }
}
