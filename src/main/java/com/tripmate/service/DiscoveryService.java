package com.tripmate.service;

import com.tripmate.entity.Destination;
import com.tripmate.repository.DestinationRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DiscoveryService {
    private final DestinationRepository destinations;

    public DiscoveryService(DestinationRepository destinations) {
        this.destinations = destinations;
    }

    public Map<String, Object> collections() {
        List<Destination> all = destinations.findAll();
        Map<String, List<Destination>> groups = new LinkedHashMap<>();
        groups.put("Popular", all.stream().filter(d -> d.getPopularity() >= 60 || d.getRating() >= 4.7).toList());
        groups.put("Hidden Gems", all.stream().filter(Destination::isHiddenGem).toList());
        groups.put("Budget Friendly", all.stream().filter(d -> d.getEstimatedCost() <= 7000).toList());
        groups.put("Adventure", byCategory(all, "Adventure"));
        groups.put("Beaches", byCategory(all, "Beaches"));
        groups.put("Hill Stations", all.stream().filter(d -> categorize(d, "Hill Stations")).toList());
        groups.put("Historical", byCategory(all, "Historical"));
        groups.put("Religious", byCategory(all, "Religious"));
        groups.put("Nature & Wildlife", all.stream().filter(d -> categorize(d, "Nature & Wildlife")).toList());
        groups.put("Family", byCategory(all, "Family"));
        groups.put("Romantic", byCategory(all, "Romantic"));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("collections", groups);
        result.put("totalDestinations", all.size());
        return result;
    }

    private List<Destination> byCategory(List<Destination> all, String category) {
        return all.stream().filter(d -> d.getCategory().equalsIgnoreCase(category)).toList();
    }

    private boolean categorize(Destination d, String collection) {
        String category = d.getCategory().toLowerCase(Locale.ROOT);
        String tags = d.getTags() == null ? "" : d.getTags().toLowerCase(Locale.ROOT);
        if (collection.equals("Hill Stations")) {
            return category.contains("mountain") || tags.contains("hill");
        }
        if (collection.equals("Nature & Wildlife")) {
            return category.contains("nature") || category.contains("wildlife") || tags.contains("wildlife") || tags.contains("nature");
        }
        return false;
    }

    public List<Destination> advancedSearch(String query, String category, Integer maxBudget, Boolean hidden,
            String tag, String season) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String t = tag == null ? "" : tag.trim().toLowerCase(Locale.ROOT);
        String s = season == null ? "" : season.trim().toLowerCase(Locale.ROOT);
        List<Destination> results = new ArrayList<>();
        for (Destination d : destinations.findAll()) {
            if (!q.isBlank() && !(d.getName() + " " + d.getRegion() + " " + d.getCategory() + " "
                    + (d.getTags() == null ? "" : d.getTags())).toLowerCase(Locale.ROOT).contains(q)) continue;
            if (category != null && !category.isBlank() && !category.equalsIgnoreCase("All")
                    && !d.getCategory().equalsIgnoreCase(category)) continue;
            if (maxBudget != null && d.getEstimatedCost() > maxBudget) continue;
            if (Boolean.TRUE.equals(hidden) && !d.isHiddenGem()) continue;
            if (!t.isBlank() && (d.getTags() == null || !d.getTags().toLowerCase(Locale.ROOT).contains(t))) continue;
            if (!s.isBlank() && !d.getBestTime().toLowerCase(Locale.ROOT).contains(s)) continue;
            results.add(d);
        }
        return results;
    }
}
