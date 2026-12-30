package com.tripmate.controller;

import com.tripmate.entity.Destination;
import com.tripmate.service.BudgetService;
import com.tripmate.service.DiscoveryService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DiscoveryController {
    private final DiscoveryService discovery;
    private final BudgetService budget;

    public DiscoveryController(DiscoveryService discovery, BudgetService budget) {
        this.discovery = discovery;
        this.budget = budget;
    }

    @GetMapping("/discovery/collections")
    public Map<String, Object> collections() {
        return discovery.collections();
    }

    @GetMapping("/discovery/search")
    public List<Destination> search(@RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer maxBudget,
            @RequestParam(required = false) Boolean hidden,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String season) {
        return discovery.advancedSearch(q, category, maxBudget, hidden, tag, season);
    }

    @PostMapping("/budget/estimate")
    public Map<String, Object> estimate(@RequestBody BudgetService.BudgetRequest request) {
        return budget.estimate(request);
    }
}
