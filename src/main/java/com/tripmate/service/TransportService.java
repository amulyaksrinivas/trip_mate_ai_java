package com.tripmate.service;

import com.tripmate.entity.Destination;
import com.tripmate.entity.Transportation;
import com.tripmate.repository.DestinationRepository;
import com.tripmate.repository.TransportationRepository;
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
public class TransportService {
    public static final List<String> MODES = List.of("Flight", "Train", "Bus", "Car", "Rental Vehicle",
            "Local Transport");

    private final TransportationRepository transport;
    private final DestinationRepository destinations;
    private final ActivityService activity;

    public TransportService(TransportationRepository transport, DestinationRepository destinations,
            ActivityService activity) {
        this.transport = transport;
        this.destinations = destinations;
        this.activity = activity;
    }

    public List<Map<String, Object>> forDestination(Long destinationId, String mode, String from) {
        List<Transportation> rows = destinationId == null
                ? transport.findAllByOrderByModeAsc()
                : transport.findByDestinationIdOrderByEstimatedCostAsc(destinationId);
        String filterMode = mode == null ? "" : mode.trim().toLowerCase(Locale.ROOT);
        String origin = from == null ? "" : from.trim().toLowerCase(Locale.ROOT);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Transportation option : rows) {
            if (!filterMode.isBlank() && !option.getMode().toLowerCase(Locale.ROOT).contains(filterMode)) continue;
            if (!origin.isBlank()
                    && !option.getFromLocation().toLowerCase(Locale.ROOT).contains(origin)) continue;
            result.add(summary(option));
        }
        if (destinationId != null) {
            appendLocalSuggestions(destinationId, result);
        }
        return result;
    }

    private void appendLocalSuggestions(Long destinationId, List<Map<String, Object>> result) {
        boolean hasLocal = result.stream().anyMatch(row -> "Local Transport".equalsIgnoreCase(String.valueOf(row.get("mode"))));
        if (hasLocal) return;
        Destination place = destinations.findById(destinationId).orElse(null);
        if (place == null) return;
        String[][] local = {
                {"Auto rickshaw", "Short city hops; meter or pre-agreed fare", "40", "15"},
                {"City bus / shuttle", "Cheapest way around town", "25", "24"},
                {"Taxi / cab", "Comfortable door-to-door rides", "18", "8"},
                {"Bike or scooter rental", "Flexible exploring for one or two", "450", "12"}
        };
        for (String[] row : local) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", null);
            item.put("destinationId", destinationId);
            item.put("destinationName", place.getName());
            item.put("mode", "Local Transport");
            item.put("service", row[0]);
            item.put("fromLocation", "Local within " + place.getName());
            item.put("toLocation", "Your stay or nearby attractions");
            item.put("estimatedCost", Double.parseDouble(row[2]));
            item.put("durationMinutes", Integer.parseInt(row[3]));
            item.put("distanceKm", 0);
            item.put("notes", row[1] + " — typical local suggestion, confirm locally.");
            item.put("suggested", true);
            result.add(item);
        }
    }

    public Map<String, Object> summary(Transportation option) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", option.getId());
        row.put("destinationId", option.getDestination().getId());
        row.put("destinationName", option.getDestination().getName());
        row.put("mode", option.getMode());
        row.put("fromLocation", option.getFromLocation());
        row.put("toLocation", option.getToLocation());
        row.put("estimatedCost", option.getEstimatedCost());
        row.put("durationMinutes", option.getDurationMinutes());
        row.put("durationLabel", formatDuration(option.getDurationMinutes()));
        row.put("distanceKm", option.getDistanceKm());
        row.put("notes", option.getNotes());
        row.put("suggested", false);
        return row;
    }

    public static String formatDuration(int minutes) {
        if (minutes <= 0) return "—";
        int hours = minutes / 60;
        int mins = minutes % 60;
        if (hours == 0) return mins + " min";
        return hours + "h" + (mins == 0 ? "" : " " + mins + "m");
    }

    @Transactional
    public Map<String, Object> create(TransportForm form) {
        Destination place = destinations.findById(form.destinationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found."));
        validate(form);
        Transportation option = transport.save(new Transportation(place, form.mode().trim(), form.fromLocation().trim(),
                form.toLocation().trim(), form.estimatedCost(), form.durationMinutes(), form.distanceKm(), form.notes()));
        activity.log("ADMIN", "TRANSPORT_ADDED", form.mode() + " option added for " + place.getName());
        return summary(option);
    }

    @Transactional
    public Map<String, Object> update(long id, TransportForm form) {
        Transportation option = transport.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transportation option not found."));
        Destination place = destinations.findById(form.destinationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found."));
        validate(form);
        option.update(place, form.mode().trim(), form.fromLocation().trim(), form.toLocation().trim(),
                form.estimatedCost(), form.durationMinutes(), form.distanceKm(), form.notes());
        transport.save(option);
        return summary(option);
    }

    @Transactional
    public void delete(long id) {
        Transportation option = transport.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transportation option not found."));
        transport.delete(option);
    }

    private void validate(TransportForm form) {
        if (form.mode() == null || form.mode().isBlank() || form.fromLocation() == null
                || form.fromLocation().isBlank() || form.toLocation() == null || form.toLocation().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mode, origin and destination are required.");
        }
        if (form.estimatedCost() < 0 || form.durationMinutes() < 0 || form.distanceKm() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cost, duration and distance cannot be negative.");
        }
    }

    public record TransportForm(long destinationId, String mode, String fromLocation, String toLocation,
            double estimatedCost, int durationMinutes, double distanceKm, String notes) { }
}
