package com.tripmate.service;

import com.tripmate.entity.Accommodation;
import com.tripmate.entity.AccommodationImage;
import com.tripmate.entity.AppUser;
import com.tripmate.entity.Destination;
import com.tripmate.entity.Review;
import com.tripmate.entity.RoomAvailability;
import com.tripmate.entity.RoomType;
import com.tripmate.entity.StayBooking;
import com.tripmate.entity.StayWishlist;
import com.tripmate.repository.AccommodationImageRepository;
import com.tripmate.repository.AccommodationRepository;
import com.tripmate.repository.DestinationRepository;
import com.tripmate.repository.ReviewRepository;
import com.tripmate.repository.RoomAvailabilityRepository;
import com.tripmate.repository.RoomTypeRepository;
import com.tripmate.repository.StayBookingRepository;
import com.tripmate.repository.StayWishlistRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StayService {
    public static final List<String> TYPES = List.of("Hotel", "Resort", "Homestay", "Hostel", "Villa",
            "Guest House", "Budget Lodge", "Luxury Stay");

    private final AccommodationRepository stays;
    private final AccommodationImageRepository images;
    private final RoomTypeRepository rooms;
    private final RoomAvailabilityRepository availability;
    private final StayWishlistRepository wishlists;
    private final StayBookingRepository bookings;
    private final DestinationRepository destinations;
    private final ReviewRepository reviews;
    private final ActivityService activity;

    public StayService(AccommodationRepository stays, AccommodationImageRepository images, RoomTypeRepository rooms,
            RoomAvailabilityRepository availability, StayWishlistRepository wishlists, StayBookingRepository bookings,
            DestinationRepository destinations, ReviewRepository reviews, ActivityService activity) {
        this.stays = stays;
        this.images = images;
        this.rooms = rooms;
        this.availability = availability;
        this.wishlists = wishlists;
        this.bookings = bookings;
        this.destinations = destinations;
        this.reviews = reviews;
        this.activity = activity;
    }

    public List<Map<String, Object>> search(StaySearch search) {
        List<Accommodation> approved = stays.findByStatusOrderByGuestRatingDesc(Accommodation.STATUS_APPROVED);
        List<Map<String, Object>> results = new ArrayList<>();
        for (Accommodation stay : approved) {
            if (!matchesDestination(stay, search.destination())) continue;
            if (!matchesType(stay, search.type())) continue;
            if (search.minPrice() != null && stay.getPricePerNight() < search.minPrice()) continue;
            if (search.maxPrice() != null && stay.getPricePerNight() > search.maxPrice()) continue;
            if (search.minStar() != null && stay.getStarRating() < search.minStar()) continue;
            if (search.minRating() != null && stay.getGuestRating() < search.minRating()) continue;
            if (!matchesAmenities(stay, search.amenities())) continue;
            Map<String, Object> summary = summary(stay, search);
            if (search.onlyAvailable() && !Boolean.TRUE.equals(summary.get("available"))) continue;
            results.add(summary);
        }
        return sort(results, search.sort());
    }

    private List<Map<String, Object>> sort(List<Map<String, Object>> results, String sort) {
        String mode = sort == null ? "" : sort.toLowerCase(Locale.ROOT);
        Comparator<Map<String, Object>> comparator = switch (mode) {
            case "price-asc" -> Comparator.comparingDouble(row -> ((Number) row.get("pricePerNight")).doubleValue());
            case "price-desc" -> Comparator.comparingDouble((Map<String, Object> row) -> ((Number) row.get("pricePerNight")).doubleValue()).reversed();
            case "rating" -> Comparator.comparingDouble((Map<String, Object> row) -> ((Number) row.get("guestRating")).doubleValue()).reversed();
            case "stars" -> Comparator.comparingDouble((Map<String, Object> row) -> ((Number) row.get("starRating")).doubleValue()).reversed();
            default -> Comparator.comparingDouble((Map<String, Object> row) -> ((Number) row.get("guestRating")).doubleValue()).reversed();
        };
        results.sort(comparator);
        return results;
    }

    private boolean matchesDestination(Accommodation stay, String destination) {
        if (destination == null || destination.isBlank()) return true;
        String q = destination.trim().toLowerCase(Locale.ROOT);
        Destination place = stay.getDestination();
        return place.getName().toLowerCase(Locale.ROOT).contains(q)
                || place.getRegion().toLowerCase(Locale.ROOT).contains(q)
                || String.valueOf(place.getId()).equals(q)
                || stay.getName().toLowerCase(Locale.ROOT).contains(q);
    }

    private boolean matchesType(Accommodation stay, String type) {
        if (type == null || type.isBlank() || type.equalsIgnoreCase("All")) return true;
        return normalizeType(stay.getType()).equals(normalizeType(type));
    }

    public static String normalizeType(String value) {
        return value == null ? "" : value.replace('_', ' ').trim().toLowerCase(Locale.ROOT);
    }

    private boolean matchesAmenities(Accommodation stay, String requested) {
        if (requested == null || requested.isBlank()) return true;
        Set<String> present = amenitySet(stay.getAmenities());
        for (String item : requested.split(",")) {
            String wanted = item.trim().toLowerCase(Locale.ROOT);
            if (wanted.isEmpty()) continue;
            boolean found = present.stream().anyMatch(a -> a.contains(wanted));
            if (!found) return false;
        }
        return true;
    }

    public static Set<String> amenitySet(String amenities) {
        if (amenities == null || amenities.isBlank()) return Set.of();
        return java.util.Arrays.stream(amenities.split(",")).map(String::trim).filter(s -> !s.isEmpty())
                .map(s -> s.toLowerCase(Locale.ROOT)).collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public Map<String, Object> summary(Accommodation stay, StaySearch search) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", stay.getId());
        row.put("name", stay.getName());
        row.put("type", stay.getType());
        row.put("destinationId", stay.getDestination().getId());
        row.put("destinationName", stay.getDestination().getName());
        row.put("region", stay.getDestination().getRegion());
        row.put("description", stay.getDescription());
        row.put("address", stay.getAddress());
        row.put("locality", stay.getLocality());
        row.put("latitude", stay.getLatitude());
        row.put("longitude", stay.getLongitude());
        row.put("pricePerNight", stay.getPricePerNight());
        row.put("starRating", stay.getStarRating());
        row.put("guestRating", stay.getGuestRating());
        row.put("reviewCount", stay.getReviewCount());
        row.put("amenities", new ArrayList<>(amenitySet(stay.getAmenities())));
        row.put("amenityText", stay.getAmenities());
        row.put("checkInTime", stay.getCheckInTime());
        row.put("checkOutTime", stay.getCheckOutTime());
        row.put("cancellationPolicy", stay.getCancellationPolicy());
        row.put("contactPhone", stay.getContactPhone());
        row.put("contactEmail", stay.getContactEmail());
        row.put("status", stay.getStatus());
        row.put("featured", stay.isFeatured());
        List<AccommodationImage> gallery = images.findByAccommodationIdOrderBySortOrderAsc(stay.getId());
        row.put("imageUrl", gallery.isEmpty() ? fallbackImage(stay) : gallery.get(0).getImageUrl());
        row.put("imageCount", gallery.size());
        row.put("mapUrl", mapUrl(stay));
        ApplyAvailability av = availabilityFor(stay, search);
        row.put("available", av.available);
        row.put("availableRooms", av.availableRooms);
        row.put("roomsRequired", av.roomsRequired);
        row.put("nights", av.nights);
        row.put("estimatedStayCost", av.estimatedStayCost);
        return row;
    }

    private String fallbackImage(Accommodation stay) {
        return "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1200&q=80";
    }

    public static String mapUrl(Accommodation stay) {
        String query = stay.getLatitude() != null && stay.getLongitude() != null
                ? stay.getLatitude() + "," + stay.getLongitude()
                : stay.getName() + " " + (stay.getLocality() == null ? "" : stay.getLocality()) + " "
                        + stay.getDestination().getName();
        return "https://www.google.com/maps/search/?api=1&query="
                + java.net.URLEncoder.encode(query, java.nio.charset.StandardCharsets.UTF_8);
    }

    private record ApplyAvailability(boolean available, int availableRooms, int roomsRequired, int nights,
            double estimatedStayCost) { }

    private ApplyAvailability availabilityFor(Accommodation stay, StaySearch search) {
        int guests = search == null || search.guests() == null ? 1 : Math.max(1, search.guests());
        int roomsNeeded = search == null || search.rooms() == null ? 1 : Math.max(1, search.rooms());
        LocalDate checkIn = search == null ? null : search.checkIn();
        LocalDate checkOut = search == null ? null : search.checkOut();
        int nights = (checkIn != null && checkOut != null && checkOut.isAfter(checkIn))
                ? (int) ChronoUnit.DAYS.between(checkIn, checkOut)
                : (search != null && search.nights() != null ? Math.max(1, search.nights()) : 1);
        List<RoomType> roomList = rooms.findByAccommodationIdOrderByPricePerNightAsc(stay.getId());
        boolean available = false;
        int bestAvailable = 0;
        double bestPrice = stay.getPricePerNight();
        for (RoomType room : roomList) {
            int availableRooms = availableForRoom(room, checkIn, checkOut);
            if (room.getMaxOccupancy() * roomsNeeded >= guests && availableRooms >= roomsNeeded) {
                available = true;
                if (availableRooms > bestAvailable) bestAvailable = availableRooms;
                if (room.getPricePerNight() < bestPrice) bestPrice = room.getPricePerNight();
            }
        }
        if (roomList.isEmpty()) {
            available = true;
            bestAvailable = 1;
        }
        return new ApplyAvailability(available, bestAvailable, roomsNeeded, nights, Math.round(bestPrice * nights * roomsNeeded));
    }

    public int availableForRoom(RoomType room, LocalDate checkIn, LocalDate checkOut) {
        int available = room.getAvailableRooms();
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) return available;
        List<RoomAvailability> rows = availability.findByRoomTypeIdAndStayDateBetween(room.getId(), checkIn, checkOut.minusDays(1));
        Map<LocalDate, Integer> byDate = new LinkedHashMap<>();
        for (RoomAvailability row : rows) byDate.put(row.getStayDate(), row.getAvailableRooms());
        for (LocalDate date = checkIn; date.isBefore(checkOut); date = date.plusDays(1)) {
            available = Math.min(available, byDate.getOrDefault(date, room.getAvailableRooms()));
        }
        return Math.max(0, available);
    }

    @Transactional
    public Map<String, Object> detail(long id, StaySearch search, boolean includeUnapproved) {
        Accommodation stay = find(id);
        if (!includeUnapproved && !Accommodation.STATUS_APPROVED.equals(stay.getStatus())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Stay not found.");
        }
        Map<String, Object> result = summary(stay, search);
        List<Map<String, Object>> gallery = new ArrayList<>();
        for (AccommodationImage image : images.findByAccommodationIdOrderBySortOrderAsc(id)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", image.getId());
            row.put("imageUrl", image.getImageUrl());
            row.put("caption", image.getCaption());
            row.put("sortOrder", image.getSortOrder());
            gallery.add(row);
        }
        result.put("images", gallery);
        LocalDate checkIn = search == null ? null : search.checkIn();
        LocalDate checkOut = search == null ? null : search.checkOut();
        List<Map<String, Object>> roomRows = new ArrayList<>();
        for (RoomType room : rooms.findByAccommodationIdOrderByPricePerNightAsc(id)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", room.getId());
            row.put("name", room.getName());
            row.put("maxOccupancy", room.getMaxOccupancy());
            row.put("totalRooms", room.getTotalRooms());
            row.put("availableRooms", availableForRoom(room, checkIn, checkOut));
            row.put("baseAvailableRooms", room.getAvailableRooms());
            row.put("pricePerNight", room.getPricePerNight());
            row.put("facilities", room.getFacilities());
            row.put("bedType", room.getBedType());
            row.put("sizeSqm", room.getSizeSqm());
            roomRows.add(row);
        }
        result.put("rooms", roomRows);
        List<Map<String, Object>> reviewRows = new ArrayList<>();
        for (Review review : reviews.findAllByAccommodationIdAndVisibleTrueOrderByCreatedAtDesc(id)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", review.getId());
            row.put("rating", review.getRating());
            row.put("comment", review.getComment());
            row.put("createdAt", review.getCreatedAt());
            row.put("userName", review.getUser().getName());
            reviewRows.add(row);
        }
        result.put("reviews", reviewRows);
        return result;
    }

    public Accommodation find(long id) {
        return stays.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stay not found."));
    }

    @Transactional
    public Map<String, Object> addToWishlist(AppUser user, long stayId) {
        Accommodation stay = find(stayId);
        StayWishlist saved = wishlists.findByUserAndAccommodationId(user, stayId)
                .orElseGet(() -> wishlists.save(new StayWishlist(user, stay)));
        return summary(saved.getAccommodation(), null);
    }

    @Transactional
    public void removeFromWishlist(AppUser user, long stayId) {
        StayWishlist saved = wishlists.findByUserAndAccommodationId(user, stayId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saved stay not found."));
        wishlists.delete(saved);
    }

    @Transactional
    public List<Map<String, Object>> wishlist(AppUser user) {
        return wishlists.findAllByUserOrderBySavedAtDesc(user).stream()
                .map(item -> {
                    Map<String, Object> row = summary(item.getAccommodation(), null);
                    row.put("savedAt", item.getSavedAt());
                    return row;
                }).toList();
    }

    public boolean isSaved(AppUser user, long stayId) {
        return user != null && wishlists.findByUserAndAccommodationId(user, stayId).isPresent();
    }

    @Transactional
    public Map<String, Object> submitReview(AppUser user, long stayId, int rating, String comment) {
        Accommodation stay = find(stayId);
        if (reviews.findByUserAndAccommodationId(user, stayId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already reviewed this stay.");
        }
        Review review = reviews.save(new Review(user, stay, rating, comment.trim()));
        List<Review> all = reviews.findAllByAccommodationIdAndVisibleTrueOrderByCreatedAtDesc(stayId);
        stay.setReviewCount(all.size());
        if (!all.isEmpty()) {
            double average = all.stream().mapToInt(Review::getRating).average().orElse(stay.getGuestRating());
            stay.setGuestRating(Math.round(average * 10.0) / 10.0);
        }
        stays.save(stay);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", review.getId());
        result.put("rating", review.getRating());
        result.put("comment", review.getComment());
        result.put("stayName", stay.getName());
        return result;
    }

    @Transactional
    public Map<String, Object> compare(List<Long> ids, StaySearch search) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Long id : ids) {
            if (id == null) continue;
            Accommodation stay = find(id);
            if (!Accommodation.STATUS_APPROVED.equals(stay.getStatus())) continue;
            rows.add(summary(stay, search));
        }
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose at least one available stay to compare.");
        }
        Map<String, Object> cheapest = rows.stream()
                .min(Comparator.comparingDouble(row -> ((Number) row.get("pricePerNight")).doubleValue())).orElse(null);
        Map<String, Object> bestRated = rows.stream()
                .max(Comparator.comparingDouble(row -> ((Number) row.get("guestRating")).doubleValue())).orElse(null);
        Map<String, Object> mostAmenities = rows.stream()
                .max(Comparator.comparingInt(row -> ((List<?>) row.get("amenities")).size())).orElse(null);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("stays", rows);
        Map<String, Object> verdict = new LinkedHashMap<>();
        verdict.put("cheapest", cheapest == null ? null : cheapest.get("name"));
        verdict.put("bestRated", bestRated == null ? null : bestRated.get("name"));
        verdict.put("mostAmenities", mostAmenities == null ? null : mostAmenities.get("name"));
        result.put("verdict", verdict);
        return result;
    }

    public List<Map<String, Object>> recommend(Long destinationId, Double totalBudget, Integer travelers,
            Integer roomsNeeded, Integer nights, String preferredType, String requiredAmenities, Double minGuestRating) {
        int people = travelers == null || travelers < 1 ? 2 : travelers;
        int roomCount = roomsNeeded == null || roomsNeeded < 1 ? Math.max(1, (int) Math.ceil(people / 2.0)) : roomsNeeded;
        int stayNights = nights == null || nights < 1 ? 3 : nights;
        StaySearch context = new StaySearch(null, null, null, people, roomCount, stayNights, null, null, null, null,
                null, requiredAmenities, false, null);
        List<Accommodation> pool = destinationId == null
                ? stays.findByStatusOrderByGuestRatingDesc(Accommodation.STATUS_APPROVED)
                : stays.findByDestinationIdAndStatusOrderByGuestRatingDesc(destinationId, Accommodation.STATUS_APPROVED);
        List<Map<String, Object>> scored = new ArrayList<>();
        for (Accommodation stay : pool) {
            if (minGuestRating != null && stay.getGuestRating() < minGuestRating) continue;
            if (!matchesAmenities(stay, requiredAmenities)) continue;
            if (preferredType != null && !preferredType.isBlank() && !preferredType.equalsIgnoreCase("Any")) {
                if (!matchesType(stay, preferredType)) continue;
            }
            double cost = stay.getPricePerNight() * stayNights * roomCount;
            boolean withinBudget = totalBudget == null || totalBudget <= 0 || cost <= totalBudget;
            double score = stay.getGuestRating() * 10 + stay.getStarRating() * 2;
            List<String> reasons = new ArrayList<>();
            if (preferredType != null && !preferredType.isBlank() && matchesType(stay, preferredType)) {
                score += 20;
                reasons.add("Matches your preferred stay type");
            }
            if (requiredAmenities != null && !requiredAmenities.isBlank()) {
                reasons.add("Has the amenities you asked for");
                score += 10;
            }
            if (withinBudget) {
                score += 12;
                reasons.add("Fits your stay budget of " + Math.round(totalBudget == null ? cost : totalBudget));
            } else {
                reasons.add("Slightly above your stay budget");
            }
            if (stay.isFeatured()) score += 4;
            if (stay.getGuestRating() >= 4.5) reasons.add("Highly rated by guests (" + stay.getGuestRating() + "/5)");
            Map<String, Object> row = summary(stay, context);
            row.put("score", Math.round(score));
            row.put("withinBudget", withinBudget);
            row.put("reasons", reasons);
            scored.add(row);
        }
        scored.sort((left, right) -> Double.compare(((Number) right.get("score")).doubleValue(),
                ((Number) left.get("score")).doubleValue()));
        return scored.stream().limit(8).toList();
    }

    @Transactional
    public Map<String, Object> createBooking(AppUser user, long stayId, BookingRequest request) {
        Accommodation stay = find(stayId);
        if (!Accommodation.STATUS_APPROVED.equals(stay.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This stay is not currently available for booking.");
        }
        RoomType room = rooms.findById(request.roomTypeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room type not found."));
        if (!room.getAccommodation().getId().equals(stayId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected room does not belong to this stay.");
        }
        if (request.checkIn() == null || request.checkOut() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-in and check-out dates are required.");
        }
        if (request.checkIn().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-in date cannot be in the past.");
        }
        if (!request.checkOut().isAfter(request.checkIn())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-out date must be after check-in date.");
        }
        int nights = (int) ChronoUnit.DAYS.between(request.checkIn(), request.checkOut());
        int guests = request.guests();
        int roomsCount = request.rooms();
        if (guests < 1 || guests > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Guests must be between 1 and 20.");
        }
        if (roomsCount < 1 || roomsCount > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rooms must be between 1 and 10.");
        }
        if (room.getMaxOccupancy() * roomsCount < guests) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Selected room capacity (" + (room.getMaxOccupancy() * roomsCount) + " guests) is not enough for " + guests + " guests. Add more rooms or choose a larger room.");
        }
        int available = availableForRoom(room, request.checkIn(), request.checkOut());
        if (available < roomsCount) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only " + available + " room(s) available for the selected dates.");
        }
        String guestName = request.guestName() == null || request.guestName().isBlank()
                ? user.getName() : request.guestName().trim();
        String guestPhone = request.guestPhone() == null ? "" : request.guestPhone().trim();
        String specialRequests = request.specialRequests() == null ? "" : request.specialRequests().trim();
        adjustRoomAvailability(room, request.checkIn(), request.checkOut(), -roomsCount);
        double totalPrice = Math.round(room.getPricePerNight() * nights * roomsCount);
        String bookingCode = "TM-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
        StayBooking saved = bookings.save(new StayBooking(user, stay, room, bookingCode, request.checkIn(),
                request.checkOut(), nights, guests, roomsCount, room.getPricePerNight(), totalPrice,
                guestName, guestPhone, specialRequests));
        activity.log(user, "STAY_BOOKED", "Booked " + roomsCount + " x " + room.getName() + " at " + stay.getName() + " (" + bookingCode + ")");
        return bookingSummary(saved, false);
    }

    @Transactional
    public List<Map<String, Object>> myBookings(AppUser user) {
        return bookings.findAllByUserOrderByCreatedAtDesc(user).stream()
                .map(booking -> bookingSummary(booking, false)).toList();
    }

    @Transactional
    public Map<String, Object> cancelBooking(AppUser user, long bookingId) {
        StayBooking booking = bookings.findByIdAndUser(bookingId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));
        if (StayBooking.STATUS_CANCELLED.equals(booking.getStatus())) {
            return bookingSummary(booking, false);
        }
        booking.setStatus(StayBooking.STATUS_CANCELLED);
        adjustRoomAvailability(booking.getRoomType(), booking.getCheckIn(), booking.getCheckOut(), booking.getRoomsCount());
        StayBooking saved = bookings.save(booking);
        activity.log(user, "BOOKING_CANCELLED", "Cancelled booking " + booking.getBookingCode());
        return bookingSummary(saved, false);
    }

    @Transactional
    public List<Map<String, Object>> allBookings() {
        return bookings.findAllByOrderByCreatedAtDesc().stream()
                .map(booking -> bookingSummary(booking, true)).toList();
    }

    @Transactional
    public Map<String, Object> updateBookingStatus(long bookingId, String status) {
        StayBooking booking = bookings.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!List.of(StayBooking.STATUS_CONFIRMED, StayBooking.STATUS_CANCELLED).contains(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be CONFIRMED or CANCELLED.");
        }
        if (normalized.equals(booking.getStatus())) {
            return bookingSummary(booking, true);
        }
        if (StayBooking.STATUS_CANCELLED.equals(normalized)) {
            adjustRoomAvailability(booking.getRoomType(), booking.getCheckIn(), booking.getCheckOut(), booking.getRoomsCount());
        } else {
            int available = availableForRoom(booking.getRoomType(), booking.getCheckIn(), booking.getCheckOut());
            if (available < booking.getRoomsCount()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Cannot re-confirm: only " + available + " room(s) available for those dates.");
            }
            adjustRoomAvailability(booking.getRoomType(), booking.getCheckIn(), booking.getCheckOut(), -booking.getRoomsCount());
        }
        booking.setStatus(normalized);
        StayBooking saved = bookings.save(booking);
        activity.log("ADMIN", "BOOKING_" + normalized, "Booking " + booking.getBookingCode() + " set to " + normalized);
        return bookingSummary(saved, true);
    }

    private void adjustRoomAvailability(RoomType room, LocalDate checkIn, LocalDate checkOut, int delta) {
        for (LocalDate date = checkIn; date.isBefore(checkOut); date = date.plusDays(1)) {
            final LocalDate day = date;
            RoomAvailability row = availability.findByRoomTypeIdAndStayDate(room.getId(), day)
                    .orElseGet(() -> new RoomAvailability(room, day, room.getAvailableRooms()));
            int updated = Math.max(0, Math.min(room.getTotalRooms(), row.getAvailableRooms() + delta));
            row.setAvailableRooms(updated);
            availability.save(row);
        }
    }

    private Map<String, Object> bookingSummary(StayBooking booking, boolean includeUser) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", booking.getId());
        row.put("bookingCode", booking.getBookingCode());
        row.put("accommodationId", booking.getAccommodation().getId());
        row.put("stayName", booking.getAccommodation().getName());
        row.put("stayType", booking.getAccommodation().getType());
        row.put("destinationName", booking.getAccommodation().getDestination().getName());
        row.put("roomTypeId", booking.getRoomType().getId());
        row.put("roomName", booking.getRoomType().getName());
        row.put("checkIn", booking.getCheckIn());
        row.put("checkOut", booking.getCheckOut());
        row.put("nights", booking.getNights());
        row.put("guests", booking.getGuests());
        row.put("rooms", booking.getRoomsCount());
        row.put("pricePerNight", booking.getPricePerNight());
        row.put("totalPrice", booking.getTotalPrice());
        row.put("guestName", booking.getGuestName());
        row.put("guestPhone", booking.getGuestPhone());
        row.put("specialRequests", booking.getSpecialRequests());
        row.put("status", booking.getStatus());
        row.put("createdAt", booking.getCreatedAt());
        if (includeUser && booking.getUser() != null) {
            row.put("userName", booking.getUser().getName());
            row.put("userEmail", booking.getUser().getEmail());
        }
        return row;
    }

    public record BookingRequest(long roomTypeId, LocalDate checkIn, LocalDate checkOut, int guests, int rooms,
            String guestName, String guestPhone, String specialRequests) { }

    public record StaySearch(String destination, LocalDate checkIn, LocalDate checkOut, Integer guests, Integer rooms,
            Integer nights, String type, Double minPrice, Double maxPrice, Double minStar, Double minRating,
            String amenities, boolean onlyAvailable, String sort) {
        public static StaySearch ofDestination(String destination) {
            return new StaySearch(destination, null, null, null, null, null, null, null, null, null, null, null, false, null);
        }
    }
}
