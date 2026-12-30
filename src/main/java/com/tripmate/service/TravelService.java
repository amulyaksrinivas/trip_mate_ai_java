package com.tripmate.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tripmate.entity.Accommodation;
import com.tripmate.entity.AppUser;
import com.tripmate.entity.Destination;
import com.tripmate.entity.ItineraryActivity;
import com.tripmate.entity.ItineraryDay;
import com.tripmate.entity.RecentlyViewed;
import com.tripmate.entity.SavedDestination;
import com.tripmate.entity.Transportation;
import com.tripmate.entity.Trip;
import com.tripmate.repository.AccommodationRepository;
import com.tripmate.repository.DestinationRepository;
import com.tripmate.repository.ItineraryActivityRepository;
import com.tripmate.repository.ItineraryDayRepository;
import com.tripmate.repository.RecentlyViewedRepository;
import com.tripmate.repository.SavedDestinationRepository;
import com.tripmate.repository.TransportationRepository;
import com.tripmate.repository.TripRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TravelService {
    private final DestinationRepository destinations;
    private final TripRepository trips;
    private final SavedDestinationRepository savedDestinations;
    private final ObjectMapper mapper;
    private final ItineraryDayRepository itineraryDays;
    private final ItineraryActivityRepository itineraryActivities;
    private final RecentlyViewedRepository recentlyViewed;
    private final AccommodationRepository accommodations;
    private final TransportationRepository transportation;

    public TravelService(DestinationRepository destinations, TripRepository trips,
            SavedDestinationRepository savedDestinations, ObjectMapper mapper) {
        this(destinations, trips, savedDestinations, mapper, null, null, null, null, null);
    }

    @Autowired
    public TravelService(DestinationRepository destinations, TripRepository trips,
            SavedDestinationRepository savedDestinations, ObjectMapper mapper,
            ItineraryDayRepository itineraryDays, ItineraryActivityRepository itineraryActivities,
            RecentlyViewedRepository recentlyViewed, AccommodationRepository accommodations,
            TransportationRepository transportation) {
        this.destinations = destinations;
        this.trips = trips;
        this.savedDestinations = savedDestinations;
        this.mapper = mapper;
        this.itineraryDays = itineraryDays;
        this.itineraryActivities = itineraryActivities;
        this.recentlyViewed = recentlyViewed;
        this.accommodations = accommodations;
        this.transportation = transportation;
    }

    public List<Destination> destinations(String query, String category, Integer budget, Boolean hidden) {
        return destinations.findAll().stream()
                .filter(place -> query == null || query.isBlank()
                        || (place.getName() + " " + place.getRegion()).toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
                .filter(place -> category == null || category.isBlank() || category.equalsIgnoreCase("All")
                        || place.getCategory().equalsIgnoreCase(category))
                .filter(place -> budget == null || place.getEstimatedCost() <= budget)
                .filter(place -> hidden == null || !hidden || place.isHiddenGem())
                .toList();
    }

    public Destination destination(long id) {
        return destinations.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found."));
    }

    public List<Map<String, Object>> attractions(long id) {
        Destination place = destination(id);
        String[] names = place.getAttractions().split(",");
        List<Map<String, Object>> results = new ArrayList<>();
        for (int index = 0; index < names.length; index++) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", names[index].trim());
            item.put("distance", index == 0 ? "0.8 km" : (index + 1) * 2.4 + " km");
            item.put("entryFee", index == 0 ? 0 : (index + 1) * 80);
            item.put("duration", (index + 1) + " hr" + (index == 0 ? "" : "s"));
            item.put("description", "A visitor favorite in " + place.getRegion() + ", with memorable local views and experiences.");
            item.put("mapUrl", "https://www.google.com/maps/search/?api=1&query="
                    + java.net.URLEncoder.encode(names[index].trim() + " " + place.getRegion(), java.nio.charset.StandardCharsets.UTF_8));
            results.add(item);
        }
        return results;
    }

    @Transactional
    public void recordView(AppUser user, long destinationId) {
        if (user == null || recentlyViewed == null) return;
        Destination place = destinations.findById(destinationId).orElse(null);
        if (place == null) return;
        RecentlyViewed view = recentlyViewed.findByUserAndDestinationId(user, destinationId)
                .orElseGet(() -> new RecentlyViewed(user, place));
        view.setViewedAt(LocalDateTime.now());
        recentlyViewed.save(view);
    }

    public Map<String, Object> plan(PlanRequest request) {
        Destination place = destinations.findAll().stream()
                .filter(item -> item.getName().equalsIgnoreCase(request.destination().trim())
                        || item.getRegion().equalsIgnoreCase(request.destination().trim()))
                .findFirst().orElse(null);
        double basePerPerson = place == null ? 4200 : place.getEstimatedCost();
        int days = request.days();
        int travelers = request.travelers();
        double total = Math.round(basePerPerson * Math.max(1, days / 3.0) * travelers);
        Map<String, Object> breakdown = budgetBreakdown(total);
        String[] places = place == null ? new String[]{"Old town walk", "Local market", "Scenic viewpoint"}
                : place.getAttractions().split(",");
        String accommodationPick = suggestStay(place, request.accommodationPreference(), travelers);
        String transportPick = suggestTransport(place, request.transportationPreference());
        List<Map<String, Object>> itinerary = new ArrayList<>();
        LocalDate start = request.startDate() == null ? LocalDate.now().plusDays(14) : request.startDate();
        for (int day = 0; day < days; day++) {
            String morningSpot = places[day % places.length].trim();
            String afternoonSpot = places[(day + 1) % places.length].trim();
            String eveningSpot = places[(day + 2) % places.length].trim();
            Map<String, Object> schedule = new LinkedHashMap<>();
            schedule.put("day", day + 1);
            schedule.put("date", start.plusDays(day).toString());
            schedule.put("morning", morningSpot + " · 8:30 AM");
            schedule.put("afternoon", afternoonSpot + " · 1:00 PM");
            schedule.put("evening", eveningSpot + " · 5:00 PM");
            schedule.put("sightseeing", morningSpot + " and " + afternoonSpot);
            schedule.put("food", day % 2 == 0
                    ? "Try a locally loved breakfast spot and regional thali for lunch."
                    : "Pick a neighborhood cafe, then explore the evening street-food lane.");
            schedule.put("restaurant", day % 2 == 0 ? "Local thali house near " + morningSpot
                    : "Cafe and street-food lane near " + eveningSpot);
            List<String> nearby = new ArrayList<>();
            for (String spot : places) nearby.add(spot.trim());
            schedule.put("nearbyAttractions", nearby);
            schedule.put("accommodation", accommodationPick);
            schedule.put("transport", transportPick);
            schedule.put("travelTip", "Start early and keep 30 minutes between stops for local transit.");
            schedule.put("dailyCost", Math.round(total / days));
            Map<String, Object> dayExpenses = new LinkedHashMap<>();
            dayExpenses.put("stay", Math.round(((Number) breakdown.get("Accommodation")).doubleValue() / days));
            dayExpenses.put("food", Math.round(((Number) breakdown.get("Food")).doubleValue() / days));
            dayExpenses.put("activities", Math.round((((Number) breakdown.get("Activities")).doubleValue()
                    + ((Number) breakdown.get("Attraction entry fees")).doubleValue()) / days));
            dayExpenses.put("transport", Math.round(((Number) breakdown.get("Transportation")).doubleValue() / days));
            schedule.put("expenses", dayExpenses);
            List<Map<String, Object>> activities = new ArrayList<>();
            activities.add(activityRow("MORNING", morningSpot, "Sightseeing and photos", 0));
            activities.add(activityRow("AFTERNOON", afternoonSpot, "Explore at a relaxed pace", 120));
            activities.add(activityRow("EVENING", eveningSpot, "Sunset views and local food", 0));
            schedule.put("activities", activities);
            itinerary.add(schedule);
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("destination", request.destination());
        response.put("startingLocation", request.startingLocation() == null ? "" : request.startingLocation());
        response.put("days", days);
        response.put("travelers", travelers);
        response.put("budget", request.budget());
        response.put("estimatedTotal", Math.round(total));
        response.put("perPerson", Math.round(total / travelers));
        response.put("remaining", Math.round(request.budget() - total));
        response.put("fitsBudget", total <= request.budget());
        response.put("breakdown", breakdown);
        response.put("expenses", breakdown);
        response.put("itinerary", itinerary);
        response.put("preferences", request.preferences() == null ? "" : request.preferences());
        response.put("accommodationPreference", request.accommodationPreference() == null ? "" : request.accommodationPreference());
        response.put("transportationPreference", request.transportationPreference() == null ? "" : request.transportationPreference());
        response.put("suggestedStay", accommodationPick);
        response.put("suggestedTransport", transportPick);
        response.put("recommendations", total > request.budget()
                ? budgetRecommendations(total, request.budget()) : List.of());
        response.put("note", "Estimates are planning guidance and can vary by season and booking time.");
        return response;
    }

    private Map<String, Object> activityRow(String slot, String title, String description, double cost) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("slot", slot);
        row.put("title", title);
        row.put("description", description);
        row.put("estimatedCost", cost);
        return row;
    }

    private List<String> budgetRecommendations(double total, double budget) {
        List<String> tips = new ArrayList<>();
        tips.add("You are about ₹" + Math.round(total - budget) + " over budget. Try a shorter trip, a budget stay, or train/bus travel.");
        tips.add("Choose a homestay or budget lodge instead of a resort to save on accommodation.");
        tips.add("Cut paid activities by one and pick free viewpoints for a relaxed day.");
        return tips;
    }

    private String suggestStay(Destination place, String preference, int travelers) {
        if (accommodations == null) return preference == null || preference.isBlank() ? "Comfortable local stay" : preference + " stay";
        List<Accommodation> approved = place == null
                ? accommodations.findByStatusOrderByGuestRatingDesc(Accommodation.STATUS_APPROVED)
                : accommodations.findByDestinationIdAndStatusOrderByGuestRatingDesc(place.getId(), Accommodation.STATUS_APPROVED);
        return approved.stream()
                .filter(stay -> preference == null || preference.isBlank()
                        || StayService.normalizeType(stay.getType()).contains(StayService.normalizeType(preference))
                        || preference.equalsIgnoreCase("Any"))
                .findFirst().map(Accommodation::getName)
                .orElse(approved.isEmpty() ? "Local stay" : approved.get(0).getName());
    }

    private String suggestTransport(Destination place, String preference) {
        if (transportation == null || place == null) {
            return preference == null || preference.isBlank() ? "Compare flight, train and bus options" : preference;
        }
        List<Transportation> options = transportation.findByDestinationIdOrderByEstimatedCostAsc(place.getId());
        return options.stream()
                .filter(option -> preference == null || preference.isBlank()
                        || option.getMode().equalsIgnoreCase(preference))
                .findFirst()
                .map(option -> option.getMode() + " from " + option.getFromLocation() + " (~₹"
                        + Math.round(option.getEstimatedCost()) + ", "
                        + TransportService.formatDuration(option.getDurationMinutes()) + ")")
                .orElse(preference == null || preference.isBlank() ? "Compare flight, train and bus options" : preference);
    }

    public Map<String, Object> budget(BudgetRequest request) {
        double perPerson = request.dailySpend() * request.days() + request.transport() + request.accommodation() * request.days();
        double total = perPerson * request.travelers();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", Math.round(total));
        result.put("perPerson", Math.round(total / request.travelers()));
        result.put("budget", request.budget());
        result.put("remaining", Math.round(request.budget() - total));
        result.put("fitsBudget", total <= request.budget());
        result.put("breakdown", budgetBreakdown(total));
        return result;
    }

    private Map<String, Object> budgetBreakdown(double total) {
        Map<String, Object> categories = new LinkedHashMap<>();
        categories.put("Transportation", Math.round(total * 0.24));
        categories.put("Accommodation", Math.round(total * 0.32));
        categories.put("Food", Math.round(total * 0.22));
        categories.put("Attraction entry fees", Math.round(total * 0.06));
        categories.put("Activities", Math.round(total * 0.08));
        categories.put("Shopping", Math.round(total * 0.04));
        categories.put("Miscellaneous", Math.round(total * 0.04));
        return categories;
    }

    public Map<String, Object> chat(String message) {
        String query = message.toLowerCase(Locale.ROOT);
        String answer;
        List<Destination> suggestions = destinations.findAll();
        if (query.contains("pack") || query.contains("packing")) {
            answer = "For a mountain trip, pack layered clothing, a light rain shell, comfortable grippy shoes, sunscreen, a refillable bottle, personal medication, and a small day bag. Check the forecast again 48 hours before you leave.";
        } else if (query.contains("karnataka")) {
            answer = "Karnataka has a lovely mix: Coorg for coffee-country walks, Hampi for monumental history, Gokarna for quieter beaches, and Chikmagalur for mountain air. For a first 3-day break, Coorg is an easy all-rounder.";
        } else if (query.contains("coorg")) {
            answer = "For three days in Coorg: spend day one around Madikeri and Raja's Seat, day two at Abbey Falls and a coffee estate, and day three on an early nature walk before a relaxed local lunch. Keep ₹7,000–₹11,000 per person aside, excluding long-distance travel.";
        } else if (query.matches(".*(under|below|budget|₹|rs\\.? ?[0-9]).*")) {
            int ceiling = query.contains("5000") ? 5000 : query.contains("10000") ? 10000 : 15000;
            List<String> names = suggestions.stream().filter(place -> place.getEstimatedCost() <= ceiling)
                    .limit(3).map(place -> place.getName() + " (about ₹" + place.getEstimatedCost() + "/person)").toList();
            answer = names.isEmpty() ? "Try a nearby day trip and travel by train or bus to keep costs down. Tell me your starting city and dates, and I can narrow it down."
                    : "Good matches in your range: " + String.join(", ", names) + ". Estimates are per person for a short stay; transport and season can change the total.";
        } else {
            answer = "I can help with destination ideas, a day-by-day plan, budget-friendly trips, or packing. Tell me your starting point, dates, group size, and rough budget for a more tailored answer.";
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("answer", answer);
        result.put("source", "TripMate travel guide");
        return result;
    }

    public Map<String, Object> checklist(String category) {
        List<String> items = new ArrayList<>(List.of("Photo ID and booking confirmations", "Phone charger and power bank", "Reusable water bottle", "Personal medicines", "Emergency contact details"));
        if (category != null && category.toLowerCase(Locale.ROOT).contains("mountain")) {
            items.addAll(List.of("Warm layers", "Rain shell", "Grippy walking shoes", "Sunscreen and lip balm"));
        } else if (category != null && category.toLowerCase(Locale.ROOT).contains("beach")) {
            items.addAll(List.of("Swimwear", "Sun protection", "Quick-dry clothes", "Waterproof phone pouch"));
        } else {
            items.addAll(List.of("Comfortable walking shoes", "Weather-appropriate layers", "Small day bag"));
        }
        return Map.of("destinationType", category == null ? "general" : category, "items", items);
    }

    public Map<String, Object> weather(String destination) {
        return Map.of("destination", destination, "available", false,
                "message", "Live forecasts are not configured. Add a weather API key in the environment to enable current conditions.");
    }

    public Map<String, Object> compare(long leftId, long rightId) {
        Destination left = destination(leftId);
        Destination right = destination(rightId);
        return Map.of("destinations", List.of(left, right), "comparison", Map.of(
                "costDifference", Math.abs(left.getEstimatedCost() - right.getEstimatedCost()),
                "lowerCost", left.getEstimatedCost() <= right.getEstimatedCost() ? left.getName() : right.getName(),
                "sharedCategory", left.getCategory().equalsIgnoreCase(right.getCategory())));
    }

    @Transactional
    public Trip saveTrip(AppUser user, PlanRequest request) {
        Map<String, Object> plan = plan(request);
        try {
            String shareCode = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            Trip saved = trips.save(new Trip(user, request.destination(), request.days(), request.travelers(), request.budget(),
                    ((Number) plan.get("estimatedTotal")).doubleValue(), request.startDate(), shareCode,
                    mapper.writeValueAsString(plan)));
            persistItinerary(saved, plan);
            return saved;
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not save the itinerary.", exception);
        }
    }

    @Transactional
    public Trip updateTrip(AppUser user, long tripId, PlanRequest request) {
        Trip trip = trips.findByIdAndOwner(tripId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found."));
        Map<String, Object> plan = plan(request);
        try {
            trip.update(request.destination(), request.days(), request.travelers(), request.budget(),
                    ((Number) plan.get("estimatedTotal")).doubleValue(), request.startDate(), mapper.writeValueAsString(plan));
            Trip saved = trips.save(trip);
            persistItinerary(saved, plan);
            return saved;
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not update the itinerary.", exception);
        }
    }

    private void persistItinerary(Trip trip, Map<String, Object> plan) {
        if (itineraryDays == null) return;
        if (!itineraryDays.findByTripIdOrderByDayNumberAsc(trip.getId()).isEmpty()) {
            if (itineraryActivities != null) itineraryActivities.deleteByDayTripId(trip.getId());
            itineraryDays.deleteByTripId(trip.getId());
        }
        Object rawItinerary = plan.get("itinerary");
        if (!(rawItinerary instanceof List<?> itinerary)) return;
        for (Object item : itinerary) {
            if (!(item instanceof Map<?, ?> day)) continue;
            int number = day.get("day") == null ? 1 : ((Number) day.get("day")).intValue();
            LocalDate date = day.get("date") == null ? null : LocalDate.parse(String.valueOf(day.get("date")));
            ItineraryDay savedDay = itineraryDays.save(new ItineraryDay(trip, number, date,
                    asText(day.get("morning")), asText(day.get("afternoon")), asText(day.get("evening")),
                    asText(day.get("food")), asText(day.get("travelTip")),
                    day.get("dailyCost") == null ? 0 : ((Number) day.get("dailyCost")).doubleValue()));
            if (itineraryActivities != null && day.get("activities") instanceof List<?> acts) {
                for (Object act : acts) {
                    if (!(act instanceof Map<?, ?> a)) continue;
                    itineraryActivities.save(new ItineraryActivity(savedDay, asText(a.get("slot")),
                            asText(a.get("title")), asText(a.get("description")),
                            a.get("estimatedCost") == null ? 0 : ((Number) a.get("estimatedCost")).doubleValue()));
                }
            }
        }
    }

    private String asText(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    public List<Trip> trips(AppUser user) { return trips.findAllByOwnerOrderByCreatedAtDesc(user); }

    @Transactional
    public void deleteTrip(AppUser user, long tripId) {
        Trip trip = trips.findByIdAndOwner(tripId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found."));
        if (itineraryDays != null) {
            if (itineraryActivities != null) itineraryActivities.deleteByDayTripId(tripId);
            itineraryDays.deleteByTripId(tripId);
        }
        trips.delete(trip);
    }

    public Map<String, Object> sharedTrip(String shareCode) {
        Trip trip = trips.findByShareCode(shareCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shared trip not found."));
        try {
            return mapper.readValue(trip.getItineraryJson(), mapper.getTypeFactory().constructMapType(Map.class, String.class, Object.class));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not load the shared itinerary.", exception);
        }
    }

    @Transactional
    public Destination saveDestination(AppUser user, long destinationId) {
        Destination place = destination(destinationId);
        return savedDestinations.findByUserAndDestinationId(user, destinationId)
                .map(SavedDestination::getDestination)
                .orElseGet(() -> savedDestinations.save(new SavedDestination(user, place)).getDestination());
    }

    @Transactional
    public List<Destination> wishlist(AppUser user) {
        return savedDestinations.findAllByUserOrderBySavedAtDesc(user).stream()
                .map(SavedDestination::getDestination).toList();
    }

    @Transactional
    public void removeDestination(AppUser user, long destinationId) {
        SavedDestination saved = savedDestinations.findByUserAndDestinationId(user, destinationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saved destination not found."));
        savedDestinations.delete(saved);
    }

    public record PlanRequest(@NotBlank String destination, @Min(1) @Max(30) int days,
            @Min(1) @Max(20) int travelers, @PositiveOrZero double budget, LocalDate startDate, String preferences,
            String startingLocation, String accommodationPreference, String transportationPreference, Integer rooms) {
        public PlanRequest(String destination, int days, int travelers, double budget, LocalDate startDate, String preferences) {
            this(destination, days, travelers, budget, startDate, preferences, null, null, null, null);
        }
    }

    public record BudgetRequest(@Min(1) @Max(60) int days, @Min(1) @Max(20) int travelers,
            @DecimalMin("0.0") double dailySpend, @DecimalMin("0.0") double transport,
            @DecimalMin("0.0") double accommodation, @PositiveOrZero double budget) { }
}
