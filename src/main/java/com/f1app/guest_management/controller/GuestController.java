package com.f1app.guest_management.controller;

import com.f1app.guest_management.model.Guest;
import com.f1app.guest_management.model.Guest.GuestStatus;
import com.f1app.guest_management.service.GuestService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/guests")
@RequiredArgsConstructor
public class GuestController {
    
    private final GuestService guestService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<Guest> createGuest(@RequestBody Guest guest) {
        return ResponseEntity.ok(guestService.createGuest(guest));
    }
    
    @GetMapping("/{guestId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<Guest> getGuestById(@PathVariable Long guestId) {
        return ResponseEntity.ok(guestService.getGuestById(guestId));
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<List<Guest>> getAllGuests() {
        return ResponseEntity.ok(guestService.getAllGuests());
    }
    
    @PutMapping("/{guestId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<Guest> updateGuest(@PathVariable Long guestId, @RequestBody Guest guestDetails) {
        return ResponseEntity.ok(guestService.updateGuest(guestId, guestDetails));
    }
    
    @DeleteMapping("/{guestId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> deleteGuest(@PathVariable Long guestId) {
        guestService.deleteGuest(guestId);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{guestId}/check-in")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<Guest> checkInGuest(@PathVariable Long guestId) {
        return ResponseEntity.ok(guestService.checkInGuest(guestId));
    }
    
    @PostMapping("/{guestId}/check-out")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<Guest> checkOutGuest(@PathVariable Long guestId) {
        return ResponseEntity.ok(guestService.checkOutGuest(guestId));
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<List<Guest>> getGuestsByStatus(@PathVariable GuestStatus status) {
        return ResponseEntity.ok(guestService.getGuestsByStatus(status));
    }
    
    @GetMapping("/search/email")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<List<Guest>> searchGuestsByEmail(@RequestParam String email) {
        return ResponseEntity.ok(guestService.searchGuestsByEmail(email));
    }
    
    @GetMapping("/search/name")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<List<Guest>> searchGuestsByName(@RequestParam String name) {
        return ResponseEntity.ok(guestService.searchGuestsByName(name));
    }
    
    @GetMapping("/count/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<GuestCountResponse> getGuestCountByStatus(@PathVariable GuestStatus status) {
        long count = guestService.getGuestCountByStatus(status);
        return ResponseEntity.ok(new GuestCountResponse(status, count));
    }
    
    @GetMapping("/date-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<Guest>> getGuestsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(guestService.getGuestsByDateRange(startDate, endDate));
    }
    
    @GetMapping("/creator/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<Guest>> getGuestsByCreator(@PathVariable Long userId) {
        return ResponseEntity.ok(guestService.getGuestsByCreator(userId));
    }
    
    // Response DTO
    public static class GuestCountResponse {
        private GuestStatus status;
        private long count;
        
        public GuestCountResponse(GuestStatus status, long count) {
            this.status = status;
            this.count = count;
        }
        
        public GuestStatus getStatus() { return status; }
        public void setStatus(GuestStatus status) { this.status = status; }
        
        public long getCount() { return count; }
        public void setCount(long count) { this.count = count; }
    }
}
