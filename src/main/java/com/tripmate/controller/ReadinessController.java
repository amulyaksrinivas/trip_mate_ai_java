package com.tripmate.controller;

import com.tripmate.entity.AppUser;
import com.tripmate.service.ReadinessService;
import java.util.List;
import java.util.Map;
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

@RestController
@RequestMapping("/api")
public class ReadinessController {
    private final ReadinessService readiness;

    public ReadinessController(ReadinessService readiness) {
        this.readiness = readiness;
    }

    @GetMapping("/readiness/packing")
    public Map<String, Object> packing(@RequestParam(required = false) String destinationType,
            @RequestParam(required = false) String category) {
        return readiness.packingTemplate(destinationType, category);
    }

    @GetMapping("/readiness/documents")
    public Map<String, Object> documents() {
        return readiness.documentChecklist();
    }

    @GetMapping("/readiness/preparation")
    public Map<String, Object> preparation() {
        return readiness.preparationChecklist();
    }

    @GetMapping("/readiness/emergency")
    public Map<String, Object> emergency(@RequestParam long destinationId) {
        return readiness.emergency(destinationId);
    }

    @GetMapping("/readiness/local-services")
    public Map<String, Object> localServices(@RequestParam long destinationId) {
        return readiness.localServices(destinationId);
    }

    @GetMapping("/readiness/safety")
    public Map<String, Object> safety(@RequestParam long destinationId) {
        return readiness.safety(destinationId);
    }

    @GetMapping("/readiness/weather")
    public Map<String, Object> weather(@RequestParam(required = false) Long destinationId,
            @RequestParam(required = false) String destination) {
        return readiness.weather(destinationId, destination);
    }

    @GetMapping("/checklists")
    public List<Map<String, Object>> checklists(Authentication authentication) {
        return readiness.listChecklists((AppUser) authentication.getPrincipal());
    }

    @PostMapping("/checklists")
    public Map<String, Object> createChecklist(@RequestBody ReadinessService.ChecklistRequest request,
            Authentication authentication) {
        return readiness.createChecklist((AppUser) authentication.getPrincipal(), request);
    }

    @PatchMapping("/checklists/{id}")
    public Map<String, Object> renameChecklist(@PathVariable long id, @RequestBody Map<String, String> body,
            Authentication authentication) {
        return readiness.renameChecklist((AppUser) authentication.getPrincipal(), id, body.get("name"));
    }

    @DeleteMapping("/checklists/{id}")
    public Map<String, String> deleteChecklist(@PathVariable long id, Authentication authentication) {
        readiness.deleteChecklist((AppUser) authentication.getPrincipal(), id);
        return Map.of("message", "Checklist deleted.");
    }

    @PostMapping("/checklists/{id}/items")
    public Map<String, Object> addItem(@PathVariable long id, @RequestBody Map<String, String> body,
            Authentication authentication) {
        return readiness.addChecklistItem((AppUser) authentication.getPrincipal(), id, body.get("label"),
                body.get("category"));
    }

    @PatchMapping("/checklists/{id}/items/{itemId}")
    public Map<String, Object> toggleItem(@PathVariable long id, @PathVariable long itemId,
            @RequestBody Map<String, Boolean> body, Authentication authentication) {
        boolean packed = Boolean.TRUE.equals(body.get("packed"));
        return readiness.toggleChecklistItem((AppUser) authentication.getPrincipal(), id, itemId, packed);
    }

    @DeleteMapping("/checklists/{id}/items/{itemId}")
    public Map<String, Object> deleteItem(@PathVariable long id, @PathVariable long itemId,
            Authentication authentication) {
        return readiness.deleteChecklistItem((AppUser) authentication.getPrincipal(), id, itemId);
    }
}
