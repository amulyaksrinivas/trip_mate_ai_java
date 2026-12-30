package com.tripmate.service;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.Destination;
import com.tripmate.entity.EmergencyContact;
import com.tripmate.entity.PackingChecklist;
import com.tripmate.entity.PackingItem;
import com.tripmate.entity.PointOfInterest;
import com.tripmate.repository.DestinationRepository;
import com.tripmate.repository.EmergencyContactRepository;
import com.tripmate.repository.PackingChecklistRepository;
import com.tripmate.repository.PackingItemRepository;
import com.tripmate.repository.PointOfInterestRepository;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReadinessService {
    private final PackingChecklistRepository checklists;
    private final PackingItemRepository items;
    private final DestinationRepository destinations;
    private final EmergencyContactRepository emergencyContacts;
    private final PointOfInterestRepository pointsOfInterest;

    public ReadinessService(PackingChecklistRepository checklists, PackingItemRepository items,
            DestinationRepository destinations, EmergencyContactRepository emergencyContacts,
            PointOfInterestRepository pointsOfInterest) {
        this.checklists = checklists;
        this.items = items;
        this.destinations = destinations;
        this.emergencyContacts = emergencyContacts;
        this.pointsOfInterest = pointsOfInterest;
    }

    public Map<String, Object> packingTemplate(String destinationType, String categoryHint) {
        String type = (destinationType == null ? "" : destinationType).toLowerCase(Locale.ROOT);
        if (type.isBlank() && categoryHint != null) type = categoryHint.toLowerCase(Locale.ROOT);
        List<Map<String, String>> grouped = new ArrayList<>();
        addGroup(grouped, "Essentials", List.of("Photo ID and booking confirmations", "Phone charger and power bank",
                "Reusable water bottle", "Personal medicines", "Emergency contact details", "Some cash and a card"));
        if (type.contains("mount") || type.contains("hill") || type.contains("trek")) {
            addGroup(grouped, "Mountain / Hill", List.of("Warm layers", "Rain shell", "Grippy walking shoes",
                    "Sunscreen and lip balm", "Thermos or flask"));
        } else if (type.contains("beach") || type.contains("coast")) {
            addGroup(grouped, "Beach", List.of("Swimwear", "Sun protection", "Quick-dry clothes",
                    "Waterproof phone pouch", "Flip flops"));
        } else if (type.contains("wild") || type.contains("nature")) {
            addGroup(grouped, "Nature & Wildlife", List.of("Neutral-coloured clothes", "Insect repellent",
                    "Binoculars", "Walking shoes", "Refillable bottle"));
        } else if (type.contains("adventure")) {
            addGroup(grouped, "Adventure", List.of("Quick-dry clothes", "Sturdy shoes", "Headlamp",
                    "First-aid kit", "Dry bag"));
        } else {
            addGroup(grouped, "Destination basics", List.of("Comfortable walking shoes",
                    "Weather-appropriate layers", "Small day bag"));
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("destinationType", type.isBlank() ? "general" : type);
        result.put("groups", grouped);
        result.put("name", "Smart packing checklist");
        return result;
    }

    private void addGroup(List<Map<String, String>> groups, String category, List<String> labels) {
        for (String label : labels) {
            Map<String, String> item = new LinkedHashMap<>();
            item.put("category", category);
            item.put("label", label);
            groups.add(item);
        }
    }

    public Map<String, Object> documentChecklist() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("name", "Travel document checklist");
        result.put("items", List.of("Government photo ID (original + copy)", "Passport / visa if travelling abroad",
                "Booking confirmations (stay, transport)", "Travel insurance details", "Driver's licence if renting a vehicle",
                "Vaccination or health records if required", "Emergency contact card"));
        return result;
    }

    public Map<String, Object> preparationChecklist() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("name", "Travel preparation checklist");
        result.put("items", List.of("Confirm check-in and check-out timings with your stay",
                "Share your itinerary with someone at home", "Download offline maps for the destination",
                "Check local weather and pack accordingly", "Arrange local transport or pickups",
                "Save emergency numbers for the destination", "Book timed attraction tickets in advance",
                "Set a travel reminder for your packing"));
        return result;
    }

    public Map<String, Object> emergency(long destinationId) {
        Destination place = destinations.findById(destinationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found."));
        List<Map<String, Object>> contacts = new ArrayList<>();
        for (EmergencyContact contact : emergencyContacts.findByDestinationIdOrderByCategoryAsc(destinationId)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", contact.getId());
            row.put("category", contact.getCategory());
            row.put("name", contact.getName());
            row.put("phone", contact.getPhone());
            row.put("address", contact.getAddress());
            row.put("notes", contact.getNotes());
            contacts.add(row);
        }
        Map<String, Object> national = new LinkedHashMap<>();
        national.put("All-emergency (India)", "112");
        national.put("Police", "100");
        national.put("Ambulance", "108");
        national.put("Fire", "101");
        national.put("Tourist helpline", "1363");
        national.put("Women's helpline", "1091");
        national.put("Child helpline", "1098");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("destinationId", place.getId());
        result.put("destinationName", place.getName());
        result.put("nationalNumbers", national);
        result.put("localContacts", contacts);
        return result;
    }

    public Map<String, Object> localServices(long destinationId) {
        Destination place = destinations.findById(destinationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found."));
        Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
        for (PointOfInterest poi : pointsOfInterest.findByDestinationIdOrderByCategoryAscNameAsc(destinationId)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", poi.getId());
            row.put("name", poi.getName());
            row.put("category", poi.getCategory());
            row.put("address", poi.getAddress());
            row.put("latitude", poi.getLatitude());
            row.put("longitude", poi.getLongitude());
            row.put("description", poi.getDescription());
            row.put("phone", poi.getPhone());
            row.put("mapUrl", mapUrl(poi.getLatitude(), poi.getLongitude(), poi.getName() + " " + place.getName()));
            grouped.computeIfAbsent(poi.getCategory(), key -> new ArrayList<>()).add(row);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("destinationId", place.getId());
        result.put("destinationName", place.getName());
        result.put("services", grouped);
        return result;
    }

    public static String mapUrl(Double latitude, Double longitude, String fallback) {
        String query = latitude != null && longitude != null ? latitude + "," + longitude : fallback;
        return "https://www.google.com/maps/search/?api=1&query="
                + java.net.URLEncoder.encode(query == null ? "" : query, java.nio.charset.StandardCharsets.UTF_8);
    }

    public Map<String, Object> safety(long destinationId) {
        Destination place = destinations.findById(destinationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found."));
        List<String> tips = new ArrayList<>(List.of(
                "Share your day plan and stay address with a trusted contact.",
                "Keep digital and physical copies of your ID and bookings.",
                "Use licensed transport after dark and confirm the route on a map.",
                "Store the local emergency numbers and your hotel's front desk number offline.",
                "Keep a small emergency buffer of cash and a backup payment method."));
        String category = place.getCategory().toLowerCase(Locale.ROOT);
        if (category.contains("beach")) {
            tips.add("Swim only in flagged zones and watch for lifeguard warnings.");
        } else if (category.contains("mountain") || category.contains("nature") || category.contains("wildlife")) {
            tips.add("If trekking or on safari, follow local guide instructions and never approach wildlife.");
        } else if (category.contains("adventure")) {
            tips.add("Choose certified operators and confirm safety equipment before adventure activities.");
        } else if (category.contains("historical") || category.contains("religious")) {
            tips.add("Dress respectfully at heritage and religious sites and follow local photography rules.");
        }
        if (place.isHiddenGem()) {
            tips.add("Hidden gems have fewer services — plan food, cash and fuel stops in advance.");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("destinationName", place.getName());
        result.put("tips", tips);
        return result;
    }

    public Map<String, Object> weather(Long destinationId, String destinationName) {
        Destination place = null;
        if (destinationId != null) place = destinations.findById(destinationId).orElse(null);
        if (place == null && destinationName != null && !destinationName.isBlank()) {
            place = destinations.findByNameContainingIgnoreCaseOrRegionContainingIgnoreCase(destinationName, destinationName)
                    .stream().findFirst().orElse(null);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        if (place == null) {
            result.put("available", false);
            result.put("message", "Choose a destination to see seasonal guidance.");
            return result;
        }
        result.put("destinationName", place.getName());
        result.put("bestTime", place.getBestTime());
        result.put("available", false);
        result.put("message", "Live forecasts are not configured. Seasonal guidance is shown from the destination profile.");
        result.put("guidance", List.of("Best visiting season: " + place.getBestTime(),
                "Typical style: " + place.getCategory() + " trip — pack accordingly.",
                "Check a weather provider 48 hours before departure for live conditions."));
        return result;
    }

    public List<Map<String, Object>> listChecklists(AppUser user) {
        return checklists.findAllByUserOrderByCreatedAtDesc(user).stream().map(this::checklistSummary).toList();
    }

    public Map<String, Object> checklistSummary(PackingChecklist checklist) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", checklist.getId());
        row.put("name", checklist.getName());
        row.put("checklistType", checklist.getChecklistType());
        row.put("destinationType", checklist.getDestinationType());
        row.put("destinationName", checklist.getDestinationName());
        row.put("createdAt", checklist.getCreatedAt());
        List<Map<String, Object>> itemRows = new ArrayList<>();
        int packed = 0;
        for (PackingItem item : items.findByChecklistIdOrderByIdAsc(checklist.getId())) {
            Map<String, Object> itemRow = new LinkedHashMap<>();
            itemRow.put("id", item.getId());
            itemRow.put("label", item.getLabel());
            itemRow.put("category", item.getCategory());
            itemRow.put("packed", item.isPacked());
            itemRow.put("custom", item.isCustom());
            if (item.isPacked()) packed++;
            itemRows.add(itemRow);
        }
        row.put("items", itemRows);
        row.put("packedCount", packed);
        row.put("totalCount", itemRows.size());
        return row;
    }

    @Transactional
    public Map<String, Object> createChecklist(AppUser user, ChecklistRequest request) {
        String type = request.checklistType() == null ? "PACKING" : request.checklistType().trim().toUpperCase(Locale.ROOT);
        String destinationType = request.destinationType() == null ? "general" : request.destinationType();
        String name = request.name() == null || request.name().isBlank() ? defaultChecklistName(type) : request.name().trim();
        PackingChecklist checklist = checklists.save(new PackingChecklist(user, name, type, destinationType,
                request.destinationName()));
        List<String> labels = request.items();
        if (labels == null || labels.isEmpty()) {
            if (type.equals("DOCUMENTS")) {
                labels = List.of("Government photo ID (original + copy)", "Booking confirmations (stay, transport)",
                        "Travel insurance details", "Emergency contact card");
            } else if (type.equals("PREPARATION")) {
                labels = List.of("Confirm stay check-in timings", "Share itinerary with someone at home",
                        "Download offline maps", "Set a travel reminder");
            } else {
                Map<String, Object> template = packingTemplate(destinationType, destinationType);
                labels = new ArrayList<>();
                for (Object group : (List<?>) template.get("groups")) {
                    labels.add(String.valueOf(((Map<?, ?>) group).get("label")));
                }
            }
        }
        for (String label : labels) {
            if (label == null || label.isBlank()) continue;
            items.save(new PackingItem(checklist, label.trim(), type.equals("PACKING") ? destinationType : type, false, false));
        }
        return checklistSummary(checklist);
    }

    private String defaultChecklistName(String type) {
        return switch (type) {
            case "DOCUMENTS" -> "Travel document checklist";
            case "PREPARATION" -> "Travel preparation checklist";
            default -> "Packing checklist";
        };
    }

    private PackingChecklist ownedChecklist(AppUser user, long checklistId) {
        PackingChecklist checklist = checklists.findById(checklistId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Checklist not found."));
        if (!checklist.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Checklist not found.");
        }
        return checklist;
    }

    @Transactional
    public Map<String, Object> renameChecklist(AppUser user, long checklistId, String name) {
        PackingChecklist checklist = ownedChecklist(user, checklistId);
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Checklist name is required.");
        }
        checklist.setName(name.trim());
        return checklistSummary(checklists.save(checklist));
    }

    @Transactional
    public Map<String, Object> addChecklistItem(AppUser user, long checklistId, String label, String category) {
        PackingChecklist checklist = ownedChecklist(user, checklistId);
        if (label == null || label.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item label is required.");
        }
        items.save(new PackingItem(checklist, label.trim(), category == null ? "Custom" : category, false, true));
        return checklistSummary(checklist);
    }

    @Transactional
    public Map<String, Object> toggleChecklistItem(AppUser user, long checklistId, long itemId, boolean packed) {
        PackingChecklist checklist = ownedChecklist(user, checklistId);
        PackingItem item = items.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Checklist item not found."));
        if (!item.getChecklist().getId().equals(checklist.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Checklist item not found.");
        }
        item.setPacked(packed);
        items.save(item);
        return checklistSummary(checklist);
    }

    @Transactional
    public Map<String, Object> deleteChecklistItem(AppUser user, long checklistId, long itemId) {
        PackingChecklist checklist = ownedChecklist(user, checklistId);
        PackingItem item = items.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Checklist item not found."));
        if (!item.getChecklist().getId().equals(checklist.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Checklist item not found.");
        }
        items.delete(item);
        return checklistSummary(checklist);
    }

    @Transactional
    public void deleteChecklist(AppUser user, long checklistId) {
        PackingChecklist checklist = ownedChecklist(user, checklistId);
        items.deleteByChecklistId(checklistId);
        checklists.delete(checklist);
    }

    public record ChecklistRequest(String name, String checklistType, String destinationType, String destinationName,
            List<String> items) { }
}
