package com.tripmate.service;

import com.tripmate.entity.Accommodation;
import com.tripmate.entity.AccommodationImage;
import com.tripmate.entity.Destination;
import com.tripmate.entity.RoomAvailability;
import com.tripmate.entity.RoomType;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StayAdminService {
    private final AccommodationRepository stays;
    private final AccommodationImageRepository images;
    private final RoomTypeRepository rooms;
    private final RoomAvailabilityRepository availability;
    private final StayWishlistRepository wishlists;
    private final StayBookingRepository bookings;
    private final ReviewRepository reviews;
    private final DestinationRepository destinations;
    private final StayService stayService;
    private final ActivityService activity;

    public StayAdminService(AccommodationRepository stays, AccommodationImageRepository images,
            RoomTypeRepository rooms, RoomAvailabilityRepository availability, StayWishlistRepository wishlists,
            StayBookingRepository bookings, ReviewRepository reviews, DestinationRepository destinations,
            StayService stayService, ActivityService activity) {
        this.stays = stays;
        this.images = images;
        this.rooms = rooms;
        this.availability = availability;
        this.wishlists = wishlists;
        this.bookings = bookings;
        this.reviews = reviews;
        this.destinations = destinations;
        this.stayService = stayService;
        this.activity = activity;
    }

    public List<Map<String, Object>> listAll(String status, String type, String query) {
        List<Accommodation> all = stays.findAllByOrderByCreatedAtDesc();
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Accommodation stay : all) {
            if (status != null && !status.isBlank() && !stay.getStatus().equalsIgnoreCase(status)) continue;
            if (type != null && !type.isBlank() && !StayService.normalizeType(stay.getType())
                    .equals(StayService.normalizeType(type))) continue;
            if (!q.isBlank() && !(stay.getName() + " " + stay.getDestination().getName() + " " + stay.getAddress())
                    .toLowerCase(Locale.ROOT).contains(q)) continue;
            Map<String, Object> row = stayService.summary(stay, null);
            row.put("roomsCount", rooms.findByAccommodationId(stay.getId()).size());
            row.put("createdAt", stay.getCreatedAt());
            rows.add(row);
        }
        return rows;
    }

    @Transactional
    public Map<String, Object> create(StayForm form) {
        Destination destination = destinations.findById(form.destinationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found."));
        validateForm(form);
        Accommodation stay = stays.save(new Accommodation(destination, form.name().trim(), form.type().trim(),
                form.description().trim(), form.address().trim(), form.locality(), form.latitude(), form.longitude(),
                form.pricePerNight(), form.starRating(), form.guestRating(), form.amenities(), form.checkInTime(),
                form.checkOutTime(), form.cancellationPolicy(), form.contactPhone(), form.contactEmail(),
                Accommodation.STATUS_PENDING, form.featured()));
        saveImages(stay, form.images());
        for (RoomForm room : form.rooms() == null ? List.<RoomForm>of() : form.rooms()) {
            addRoomInternal(stay, room);
        }
        activity.log("ADMIN", "STAY_CREATED", "Listed stay " + stay.getName() + " in " + destination.getName());
        return stayService.summary(stay, null);
    }

    @Transactional
    public Map<String, Object> update(long id, StayForm form) {
        Accommodation stay = stayService.find(id);
        Destination destination = destinations.findById(form.destinationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found."));
        validateForm(form);
        stay.update(destination, form.name().trim(), form.type().trim(), form.description().trim(),
                form.address().trim(), form.locality(), form.latitude(), form.longitude(), form.pricePerNight(),
                form.starRating(), form.guestRating(), form.amenities(), form.checkInTime(), form.checkOutTime(),
                form.cancellationPolicy(), form.contactPhone(), form.contactEmail(), form.featured());
        stays.save(stay);
        if (form.images() != null) {
            images.deleteByAccommodationId(id);
            saveImages(stay, form.images());
        }
        activity.log("ADMIN", "STAY_UPDATED", "Updated stay " + stay.getName());
        return stayService.summary(stay, null);
    }

    @Transactional
    public Map<String, Object> setStatus(long id, String status) {
        Accommodation stay = stayService.find(id);
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!List.of(Accommodation.STATUS_PENDING, Accommodation.STATUS_APPROVED, Accommodation.STATUS_REJECTED)
                .contains(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be APPROVED, REJECTED or PENDING.");
        }
        stay.setStatus(normalized);
        stays.save(stay);
        activity.log("ADMIN", "STAY_" + normalized, stay.getName() + " marked " + normalized);
        return stayService.summary(stay, null);
    }

    @Transactional
    public void delete(long id) {
        Accommodation stay = stayService.find(id);
        bookings.deleteByAccommodationId(id);
        for (RoomType room : rooms.findByAccommodationId(id)) {
            availability.deleteByRoomTypeId(room.getId());
        }
        rooms.deleteByAccommodationId(id);
        images.deleteByAccommodationId(id);
        wishlists.deleteByAccommodationId(id);
        reviews.deleteByAccommodationId(id);
        stays.delete(stay);
        activity.log("ADMIN", "STAY_DELETED", "Removed stay " + stay.getName());
    }

    @Transactional
    public Map<String, Object> addImage(long stayId, String imageUrl, String caption) {
        Accommodation stay = stayService.find(stayId);
        if (imageUrl == null || imageUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image URL is required.");
        }
        int order = images.findByAccommodationIdOrderBySortOrderAsc(stayId).size();
        AccommodationImage image = images.save(new AccommodationImage(stay, imageUrl.trim(), caption, order));
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", image.getId());
        row.put("imageUrl", image.getImageUrl());
        row.put("caption", image.getCaption());
        row.put("sortOrder", image.getSortOrder());
        return row;
    }

    @Transactional
    public void deleteImage(long imageId) {
        AccommodationImage image = images.findById(imageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found."));
        images.delete(image);
    }

    @Transactional
    public Map<String, Object> addRoom(long stayId, RoomForm form) {
        Accommodation stay = stayService.find(stayId);
        RoomType room = addRoomInternal(stay, form);
        syncPriceFromRooms(stay);
        return roomSummary(room);
    }

    @Transactional
    public Map<String, Object> updateRoom(long roomId, RoomForm form) {
        RoomType room = rooms.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room type not found."));
        validateRoom(form);
        room.update(form.name().trim(), form.maxOccupancy(), form.totalRooms(), form.availableRooms(),
                form.pricePerNight(), form.facilities(), form.bedType(), form.sizeSqm());
        rooms.save(room);
        syncPriceFromRooms(room.getAccommodation());
        return roomSummary(room);
    }

    @Transactional
    public void deleteRoom(long roomId) {
        RoomType room = rooms.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room type not found."));
        Accommodation stay = room.getAccommodation();
        bookings.deleteByRoomTypeId(roomId);
        availability.deleteByRoomTypeId(roomId);
        rooms.delete(room);
        syncPriceFromRooms(stay);
    }

    @Transactional
    public Map<String, Object> setAvailability(long roomId, LocalDate from, LocalDate to, int availableRooms) {
        RoomType room = rooms.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room type not found."));
        if (from == null || to == null || to.isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide a valid date range.");
        }
        if (availableRooms < 0 || availableRooms > room.getTotalRooms()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Available rooms must be between 0 and " + room.getTotalRooms() + ".");
        }
        int updated = 0;
        for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
            final LocalDate day = date;
            RoomAvailability row = availability.findByRoomTypeIdAndStayDate(roomId, day)
                    .orElseGet(() -> new RoomAvailability(room, day, room.getAvailableRooms()));
            row.setAvailableRooms(availableRooms);
            availability.save(row);
            updated++;
        }
        room.setAvailableRooms(availableRooms);
        rooms.save(room);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("roomTypeId", roomId);
        result.put("roomName", room.getName());
        result.put("from", from);
        result.put("to", to);
        result.put("availableRooms", availableRooms);
        result.put("daysUpdated", updated);
        return result;
    }

    private RoomType addRoomInternal(Accommodation stay, RoomForm form) {
        validateRoom(form);
        return rooms.save(new RoomType(stay, form.name().trim(), form.maxOccupancy(), form.totalRooms(),
                form.availableRooms(), form.pricePerNight(), form.facilities(), form.bedType(), form.sizeSqm()));
    }

    private void syncPriceFromRooms(Accommodation stay) {
        List<RoomType> list = rooms.findByAccommodationIdOrderByPricePerNightAsc(stay.getId());
        if (!list.isEmpty()) {
            stay.setPricePerNight(list.get(0).getPricePerNight());
            stays.save(stay);
        }
    }

    private void saveImages(Accommodation stay, List<String> urls) {
        if (urls == null) return;
        int order = 0;
        for (String url : urls) {
            if (url == null || url.isBlank()) continue;
            images.save(new AccommodationImage(stay, url.trim(), stay.getName(), order++));
        }
    }

    private void validateForm(StayForm form) {
        if (form.name() == null || form.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stay name is required.");
        }
        if (form.pricePerNight() < 0 || form.starRating() < 0 || form.starRating() > 5
                || form.guestRating() < 0 || form.guestRating() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ratings must be between 0 and 5 and price cannot be negative.");
        }
    }

    private void validateRoom(RoomForm form) {
        if (form.name() == null || form.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Room name is required.");
        }
        if (form.maxOccupancy() < 1 || form.totalRooms() < 1 || form.availableRooms() < 0
                || form.availableRooms() > form.totalRooms() || form.pricePerNight() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check room occupancy, room counts and price.");
        }
    }

    public Map<String, Object> roomSummary(RoomType room) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", room.getId());
        row.put("accommodationId", room.getAccommodation().getId());
        row.put("name", room.getName());
        row.put("maxOccupancy", room.getMaxOccupancy());
        row.put("totalRooms", room.getTotalRooms());
        row.put("availableRooms", room.getAvailableRooms());
        row.put("pricePerNight", room.getPricePerNight());
        row.put("facilities", room.getFacilities());
        row.put("bedType", room.getBedType());
        row.put("sizeSqm", room.getSizeSqm());
        return row;
    }

    public List<Map<String, Object>> listRooms(long stayId) {
        return rooms.findByAccommodationIdOrderByPricePerNightAsc(stayId).stream().map(this::roomSummary).toList();
    }

    public record StayForm(long destinationId, String name, String type, String description, String address,
            String locality, Double latitude, Double longitude, double pricePerNight, double starRating,
            double guestRating, String amenities, String checkInTime, String checkOutTime,
            String cancellationPolicy, String contactPhone, String contactEmail, boolean featured,
            List<String> images, List<RoomForm> rooms) { }

    public record RoomForm(String name, int maxOccupancy, int totalRooms, int availableRooms, double pricePerNight,
            String facilities, String bedType, Integer sizeSqm) { }
}
