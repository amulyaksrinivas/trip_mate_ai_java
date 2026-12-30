package com.tripmate.controller;

import com.tripmate.service.StayAdminService;
import com.tripmate.service.StayService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/stays")
public class AdminStayController {
    private final StayAdminService stays;
    private final StayService stayService;

    public AdminStayController(StayAdminService stays, StayService stayService) {
        this.stays = stays;
        this.stayService = stayService;
    }

    @GetMapping
    public List<Map<String, Object>> list(@RequestParam(required = false) String status,
            @RequestParam(required = false) String type, @RequestParam(required = false) String q) {
        return stays.listAll(status, type, q);
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody StayAdminService.StayForm form) {
        return stays.create(form);
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable long id, @RequestBody StayAdminService.StayForm form) {
        return stays.update(id, form);
    }

    @PatchMapping("/{id}/status")
    public Map<String, Object> setStatus(@PathVariable long id, @RequestBody Map<String, String> body) {
        return stays.setStatus(id, body.get("status"));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable long id) {
        stays.delete(id);
        return Map.of("message", "Stay removed.");
    }

    @PostMapping("/{id}/images")
    public Map<String, Object> addImage(@PathVariable long id, @RequestBody Map<String, String> body) {
        return stays.addImage(id, body.get("imageUrl"), body.get("caption"));
    }

    @DeleteMapping("/images/{imageId}")
    public Map<String, String> deleteImage(@PathVariable long imageId) {
        stays.deleteImage(imageId);
        return Map.of("message", "Image removed.");
    }

    @GetMapping("/{id}/rooms")
    public List<Map<String, Object>> rooms(@PathVariable long id) {
        return stays.listRooms(id);
    }

    @PostMapping("/{id}/rooms")
    public Map<String, Object> addRoom(@PathVariable long id, @RequestBody StayAdminService.RoomForm form) {
        return stays.addRoom(id, form);
    }

    @PutMapping("/rooms/{roomId}")
    public Map<String, Object> updateRoom(@PathVariable long roomId, @RequestBody StayAdminService.RoomForm form) {
        return stays.updateRoom(roomId, form);
    }

    @DeleteMapping("/rooms/{roomId}")
    public Map<String, String> deleteRoom(@PathVariable long roomId) {
        stays.deleteRoom(roomId);
        return Map.of("message", "Room type removed.");
    }

    @PutMapping("/rooms/{roomId}/availability")
    public Map<String, Object> setAvailability(@PathVariable long roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam int availableRooms) {
        return stays.setAvailability(roomId, from, to, availableRooms);
    }

    @GetMapping("/bookings")
    public List<Map<String, Object>> allBookings() {
        return stayService.allBookings();
    }

    @PatchMapping("/bookings/{id}/status")
    public Map<String, Object> updateBookingStatus(@PathVariable long id, @RequestBody Map<String, String> body) {
        return stayService.updateBookingStatus(id, body.get("status"));
    }
}
