package com.tripmate.service;

import com.tripmate.entity.Destination;
import com.tripmate.repository.DestinationRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BudgetService {
    private final DestinationRepository destinations;

    public BudgetService(DestinationRepository destinations) {
        this.destinations = destinations;
    }

    public Map<String, Object> estimate(BudgetRequest request) {
        int days = Math.max(1, request.days());
        int nights = request.nights() == null ? Math.max(1, days - 1) : Math.max(0, request.nights());
        int travelers = Math.max(1, request.travelers());
        int rooms = request.rooms() == null ? Math.max(1, (int) Math.ceil(travelers / 2.0)) : Math.max(1, request.rooms());

        double accommodationPerNight = request.accommodationPerNight() > 0
                ? request.accommodationPerNight()
                : defaultAccommodationRate(request.destinationId());
        double transport = (request.transportPerPerson() + request.transportGroupCost());
        transport = request.transportPerPerson() * travelers + request.transportGroupCost();
        double accommodation = accommodationPerNight * nights * rooms;
        double food = valueOr(request.foodPerPersonPerDay(), 900) * travelers * days;
        double attractions = valueOr(request.attractionFeesPerPerson(), 600) * travelers;
        double activities = valueOr(request.activitiesPerPerson(), 500) * travelers;
        double shopping = valueOr(request.shoppingPerPerson(), 500) * travelers;
        double misc = valueOr(request.miscellaneousPerPerson(), 300) * travelers;

        Map<String, Object> categories = new LinkedHashMap<>();
        categories.put("Transportation", Math.round(transport));
        categories.put("Accommodation", Math.round(accommodation));
        categories.put("Food", Math.round(food));
        categories.put("Attraction entry fees", Math.round(attractions));
        categories.put("Activities", Math.round(activities));
        categories.put("Shopping", Math.round(shopping));
        categories.put("Miscellaneous", Math.round(misc));

        double total = transport + accommodation + food + attractions + activities + shopping + misc;
        double totalBudget = request.totalBudget();
        double remaining = totalBudget - total;
        boolean fits = request.totalBudget() <= 0 || total <= request.totalBudget();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("days", days);
        result.put("nights", nights);
        result.put("travelers", travelers);
        result.put("rooms", rooms);
        result.put("breakdown", categories);
        result.put("total", Math.round(total));
        result.put("perPerson", Math.round(total / travelers));
        result.put("perDay", Math.round(total / days));
        result.put("perDayPerPerson", Math.round(total / (days * (double) travelers)));
        result.put("budget", Math.round(totalBudget));
        result.put("budgetPerPerson", Math.round(totalBudget / travelers));
        result.put("remaining", Math.round(remaining));
        result.put("fitsBudget", fits);
        result.put("overshoot", fits ? 0 : Math.round(-remaining));
        result.put("suggestions", suggestions(total, totalBudget, categories, days, travelers, nights, rooms));
        return result;
    }

    private double defaultAccommodationRate(Long destinationId) {
        if (destinationId != null) {
            Destination place = destinations.findById(destinationId).orElse(null);
            if (place != null) {
                return Math.max(800, Math.round(place.getEstimatedCost() * 0.22));
            }
        }
        return 1800;
    }

    private double valueOr(double value, double fallback) {
        return value > 0 ? value : fallback;
    }

    private List<String> suggestions(double total, double budget, Map<String, Object> categories, int days,
            int travelers, int nights, int rooms) {
        List<String> tips = new ArrayList<>();
        if (budget <= 0 || total <= budget) {
            tips.add("You have " + Math.round(Math.max(0, budget - total)) + " spare. Keep a small buffer for local surprises.");
            return tips;
        }
        double overshoot = total - budget;
        double accommodation = ((Number) categories.get("Accommodation")).doubleValue();
        double food = ((Number) categories.get("Food")).doubleValue();
        double transport = ((Number) categories.get("Transportation")).doubleValue();
        tips.add("You are about " + Math.round(overshoot) + " over budget. Pick one or two changes below.");
        if (accommodation > 0) {
            tips.add("Choose a cheaper room type or stay outside the busiest area to cut your stay cost of "
                    + Math.round(accommodation) + ".");
        }
        if (transport > 0) {
            tips.add("Compare train or bus options — travel costs are currently " + Math.round(transport) + ".");
        }
        if (food > 0) {
            tips.add("Mix one local meal with a simple breakfast to trim your food spend of " + Math.round(food) + ".");
        }
        if (days > 1) {
            tips.add("Dropping one day would save roughly " + Math.round(total / days) + ".");
        }
        if (nights > 1 && rooms > 0) {
            tips.add("Reducing one night's stay saves about " + Math.round(accommodation / nights) + ".");
        }
        return tips;
    }

    public record BudgetRequest(Long destinationId, Integer days, Integer nights, Integer travelers, Integer rooms,
            double transportPerPerson, double transportGroupCost, double accommodationPerNight,
            double foodPerPersonPerDay, double attractionFeesPerPerson, double activitiesPerPerson,
            double shoppingPerPerson, double miscellaneousPerPerson, double totalBudget) {
        public BudgetRequest(Integer days, Integer travelers, double accommodationPerNight, double foodPerPersonPerDay,
                double transportPerPerson, double totalBudget) {
            this(null, days, null, travelers, null, transportPerPerson, 0, accommodationPerNight,
                    foodPerPersonPerDay, 0, 0, 0, 0, totalBudget);
        }
    }
}
