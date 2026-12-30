package com.tripmate.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.tripmate.entity.AppUser;
import com.tripmate.entity.ChatMessage;
import com.tripmate.entity.Destination;
import com.tripmate.repository.ChatMessageRepository;
import com.tripmate.repository.DestinationRepository;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AssistantService {
    private static final Pattern DAYS = Pattern.compile("(\\d+)\\s*(?:-|\\s)?\\s*day");
    private static final Pattern MONEY = Pattern.compile("(?:under|below|less than|within|₹|rs\\.?\\s*)\\s*([0-9][0-9,]*)");

    private final DestinationRepository destinations;
    private final ChatMessageRepository chats;
    private final TravelService travel;
    private final StayService stays;
    private final TransportService transport;
    private final ReadinessService readiness;
    private final ObjectMapper mapper;
    private final String apiKey;
    private final String apiUrl;
    private final String apiModel;

    public AssistantService(DestinationRepository destinations, ChatMessageRepository chats, TravelService travel,
            StayService stays, TransportService transport, ReadinessService readiness, ObjectMapper mapper,
            @Value("${tripmate.ai.api-key:}") String apiKey,
            @Value("${tripmate.ai.url:https://api.openai.com/v1/chat/completions}") String apiUrl,
            @Value("${tripmate.ai.model:gpt-4o-mini}") String apiModel) {
        this.destinations = destinations;
        this.chats = chats;
        this.travel = travel;
        this.stays = stays;
        this.transport = transport;
        this.readiness = readiness;
        this.mapper = mapper;
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.apiModel = apiModel;
    }

    public Map<String, Object> chat(AppUser user, String message, String sessionKey) {
        String trimmed = message == null ? "" : message.trim();
        if (user != null) {
            chats.save(new ChatMessage(user, sessionKey, "USER", trimmed));
        }
        Map<String, Object> reply = new LinkedHashMap<>();
        reply.put("answer", answer(user, trimmed));
        reply.put("source", "TripMate travel guide");
        if (user != null) {
            chats.save(new ChatMessage(user, sessionKey, "ASSISTANT", String.valueOf(reply.get("answer"))));
        }
        return reply;
    }

    private String answer(AppUser user, String message) {
        String lower = message.toLowerCase(Locale.ROOT);
        if (apiKey != null && !apiKey.isBlank()) {
            String remote = callAi(message);
            if (remote != null) return remote;
        }
        return fallback(lower, message);
    }

    private String callAi(String message) {
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            ObjectNode body = mapper.createObjectNode();
            body.put("model", apiModel);
            ArrayNode messages = body.putArray("messages");
            messages.addObject().put("role", "system").put("content",
                    "You are TripMate AI, a concise India travel planning assistant. Suggest realistic estimates in INR.");
            messages.addObject().put("role", "user").put("content", message);
            body.put("max_tokens", 350);
            body.put("temperature", 0.6);
            HttpRequest request = HttpRequest.newBuilder(URI.create(apiUrl))
                    .timeout(Duration.ofSeconds(12))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) return null;
            JsonNode root = mapper.readTree(response.body());
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            return content.isTextual() && !content.asText().isBlank() ? content.asText().trim() : null;
        } catch (Exception exception) {
            return null;
        }
    }

    private String fallback(String lower, String original) {
        if (lower.contains("pack") || lower.contains("checklist")) {
            return "Packing essentials: photo ID and bookings, charger and power bank, reusable bottle, personal "
                    + "medicines and emergency contacts. Add weather layers for hills, sun protection for beaches, "
                    + "and insect repellent for wildlife trips.";
        }
        Destination mentioned = findDestination(original);
        Matcher dayMatcher = DAYS.matcher(lower);
        if (dayMatcher.find()) {
            int days = Math.min(30, Math.max(1, Integer.parseInt(dayMatcher.group(1))));
            if (mentioned != null) {
                int travelers = 2;
                double budget = mentioned.getEstimatedCost() * Math.max(1, days / 3.0) * travelers;
                var plan = travel.plan(new TravelService.PlanRequest(mentioned.getName(), days, travelers,
                        Math.round(budget * 1.2), LocalDate.now().plusDays(14), "Balanced"));
                return planSummary(mentioned, days, plan);
            }
            return "Tell me where you want to go and I'll build a " + days + "-day plan with a realistic budget.";
        }
        if (lower.contains("compare") || lower.contains(" vs ") || lower.contains("versus")) {
            return compareDestinations(original);
        }
        if (lower.contains("stay") || lower.contains("hotel") || lower.contains("accommodation") || lower.contains("hostel")) {
            return staysAnswer(mentioned, lower);
        }
        if (lower.contains("transport") || lower.contains("how to reach") || lower.contains("flight")
                || lower.contains("train") || lower.contains("bus")) {
            return transportAnswer(mentioned);
        }
        if (lower.contains("near") || lower.contains("nearby") || lower.contains("around")) {
            if (mentioned != null) {
                List<Map<String, Object>> items = travel.attractions(mentioned.getId());
                StringBuilder builder = new StringBuilder("Places near " + mentioned.getName() + ": ");
                for (int i = 0; i < Math.min(4, items.size()); i++) {
                    builder.append(items.get(i).get("name"));
                    if (i < Math.min(4, items.size()) - 1) builder.append(", ");
                }
                return builder + ". Open the Nearby places page for map links.";
            }
            return "Share the destination or hotel name and I'll list attractions nearby.";
        }
        if (lower.contains("budget") || lower.contains("cost") || lower.contains("expensive")) {
            if (mentioned != null) {
                return mentioned.getName() + " typically needs about ₹" + mentioned.getEstimatedCost()
                        + " per person for a short 3-day trip — transport, stay and food included. "
                        + "For 2 travelers over 3 days that's roughly ₹" + (mentioned.getEstimatedCost() * 2) + ".";
            }
            return "A comfortable 3-day trip for two in India usually costs ₹18,000–₹30,000, depending on stay and season.";
        }
        Matcher moneyMatcher = MONEY.matcher(lower);
        if (moneyMatcher.find()) {
            int budget = Integer.parseInt(moneyMatcher.group(1).replace(",", ""));
            List<String> names = destinations.findAll().stream()
                    .filter(place -> place.getEstimatedCost() <= budget).limit(4)
                    .map(place -> place.getName() + " (₹" + place.getEstimatedCost() + "/person)").toList();
            if (!names.isEmpty()) {
                return "Good destinations under ₹" + budget + ": " + String.join(", ", names) + ".";
            }
            return "That budget is tight for a full trip. Consider a nearby day trip by train or bus and a homestay.";
        }
        if (mentioned != null) {
            return mentioned.getName() + " in " + mentioned.getRegion() + " is best between " + mentioned.getBestTime()
                    + ". " + mentioned.getDescription();
        }
        for (String region : List.of("karnataka", "kerala", "rajasthan", "goa", "punjab", "uttarakhand")) {
            if (lower.contains(region)) {
                List<String> hits = destinations.findAll().stream()
                        .filter(d -> d.getRegion().toLowerCase(Locale.ROOT).contains(region))
                        .map(Destination::getName).toList();
                if (!hits.isEmpty()) {
                    return "Places in " + Character.toUpperCase(region.charAt(0)) + region.substring(1) + ": "
                            + String.join(", ", hits) + ".";
                }
            }
        }
        return "I can suggest destinations by budget, plan a day-by-day trip, find stays, compare two places, "
                + "suggest transport, check nearby attractions, estimate a budget or build a packing checklist. "
                + "Ask something like: \"Plan a 5-day trip to Coorg\".";
    }

    private String planSummary(Destination place, int days, Map<String, Object> plan) {
        StringBuilder builder = new StringBuilder();
        builder.append(days).append("-day plan for ").append(place.getName()).append(":\n");
        List<?> itinerary = (List<?>) plan.get("itinerary");
        for (int i = 0; i < itinerary.size(); i++) {
            Map<?, ?> day = (Map<?, ?>) itinerary.get(i);
            builder.append("Day ").append(day.get("day")).append(": ").append(day.get("morning"))
                    .append("; afternoon: ").append(day.get("afternoon")).append("; evening: ")
                    .append(day.get("evening")).append("\n");
        }
        builder.append("Estimated total ₹").append(plan.get("estimatedTotal"))
                .append(" for ").append(plan.get("travelers")).append(" travelers.");
        return builder.toString();
    }

    private String staysAnswer(Destination place, String lower) {
        String hint = place == null ? null : place.getName();
        StayService.StaySearch search = new StayService.StaySearch(hint, null, null, 2, 1, 3, null, null, null,
                3.0, null, lower.contains("family") ? "wifi,family" : null, false, "rating");
        List<Map<String, Object>> found = stays.search(search);
        if (found.isEmpty()) {
            found = stays.search(new StayService.StaySearch(null, null, null, 2, 1, 3, null, null, null,
                    null, null, null, false, "rating"));
        }
        if (found.isEmpty()) return "No approved stays are listed yet. Admins can add accommodations from the admin panel.";
        StringBuilder builder = new StringBuilder("Affordable stays");
        if (hint != null) builder.append(" in ").append(hint);
        builder.append(": ");
        found.stream().limit(3).forEach(row -> builder.append(row.get("name")).append(" (₹")
                .append(Math.round(((Number) row.get("pricePerNight")).doubleValue())).append("/night, ")
                .append(row.get("type")).append(") ").toString());
        return builder.toString().trim() + ". Open the Stays page for filters and comparison.";
    }

    private String transportAnswer(Destination place) {
        if (place == null) {
            return "Most Indian destinations are reachable by train, bus, or a short flight. Share the destination "
                    + "and I'll list typical options, costs and travel time.";
        }
        List<Map<String, Object>> options = transport.forDestination(place.getId(), null, null);
        if (options.isEmpty()) {
            return "Transportation estimates for " + place.getName() + " are not added yet.";
        }
        StringBuilder builder = new StringBuilder("Ways to reach ").append(place.getName()).append(": ");
        for (int i = 0; i < Math.min(4, options.size()); i++) {
            Map<String, Object> row = options.get(i);
            builder.append(row.get("mode")).append(" from ").append(row.get("fromLocation")).append(" (~₹")
                    .append(Math.round(((Number) row.get("estimatedCost")).doubleValue())).append(")");
            if (i < Math.min(4, options.size()) - 1) builder.append(", ");
        }
        return builder + ".";
    }

    private String compareDestinations(String original) {
        List<Destination> found = new ArrayList<>();
        String lower = original.toLowerCase(Locale.ROOT);
        for (Destination place : destinations.findAll()) {
            if (lower.contains(place.getName().toLowerCase(Locale.ROOT))) found.add(place);
        }
        if (found.size() < 2) {
            return "Tell me two destinations to compare, for example: \"Compare Coorg and Hampi\".";
        }
        Destination left = found.get(0);
        Destination right = found.get(1);
        String verdict = left.getEstimatedCost() <= right.getEstimatedCost() ? left.getName() : right.getName();
        return left.getName() + " (₹" + left.getEstimatedCost() + ", " + left.getCategory() + ", " + left.getBestTime()
                + ") vs " + right.getName() + " (₹" + right.getEstimatedCost() + ", " + right.getCategory() + ", "
                + right.getBestTime() + "). Cheaper per person: " + verdict + ".";
    }

    private Destination findDestination(String message) {
        String lower = message.toLowerCase(Locale.ROOT);
        for (Destination place : destinations.findAll()) {
            if (lower.contains(place.getName().toLowerCase(Locale.ROOT))) return place;
        }
        return null;
    }

    public List<Map<String, Object>> history(AppUser user) {
        return chats.findAllByUserOrderByCreatedAtDesc(user).stream().limit(40).map(item -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getId());
            row.put("role", item.getRole());
            row.put("message", item.getMessage());
            row.put("createdAt", item.getCreatedAt());
            return row;
        }).toList();
    }
}
