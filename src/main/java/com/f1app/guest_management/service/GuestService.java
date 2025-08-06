package com.f1app.guest_management.service;

import com.f1app.guest_management.model.Guest;
import com.f1app.guest_management.model.Guest.GuestStatus;
import com.f1app.guest_management.model.User;
import com.f1app.guest_management.repository.GuestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class GuestService {
    
    private final GuestRepository guestRepository;
    private final UserService userService;
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public Guest createGuest(Guest guest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = (User) userService.loadUserByUsername(username);
        
        guest.setCreatedBy(currentUser);
        guest.setCreatedAt(LocalDateTime.now());
        guest.setUpdatedAt(LocalDateTime.now());
        
        return guestRepository.save(guest);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public Guest updateGuest(Long guestId, Guest guestDetails) {
        Guest guest = getGuestById(guestId);
        
        guest.setFirstName(guestDetails.getFirstName());
        guest.setLastName(guestDetails.getLastName());
        guest.setEmail(guestDetails.getEmail());
        guest.setPhoneNumber(guestDetails.getPhoneNumber());
        guest.setStatus(guestDetails.getStatus());
        
        return guestRepository.save(guest);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deleteGuest(Long guestId) {
        guestRepository.deleteById(guestId);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public Guest checkInGuest(Long guestId) {
        Guest guest = getGuestById(guestId);
        guest.setStatus(GuestStatus.CHECKED_IN);
        guest.setCheckInTime(LocalDateTime.now());
        return guestRepository.save(guest);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public Guest checkOutGuest(Long guestId) {
        Guest guest = getGuestById(guestId);
        guest.setStatus(GuestStatus.CHECKED_OUT);
        guest.setCheckOutTime(LocalDateTime.now());
        return guestRepository.save(guest);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public Guest getGuestById(Long guestId) {
        return guestRepository.findById(guestId)
                .orElseThrow(() -> new RuntimeException("Guest not found"));
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public List<Guest> getAllGuests() {
        return guestRepository.findAll();
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public List<Guest> getGuestsByStatus(GuestStatus status) {
        return guestRepository.findByStatus(status);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public List<Guest> searchGuestsByEmail(String email) {
        return guestRepository.findByEmailContainingIgnoreCase(email);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public List<Guest> searchGuestsByName(String name) {
        return guestRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public long getGuestCountByStatus(GuestStatus status) {
        return guestRepository.countByStatus(status);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<Guest> getGuestsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return guestRepository.findGuestsByCheckInDateRange(startDate, endDate);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<Guest> getGuestsByCreator(Long userId) {
        return guestRepository.findByCreatedBy_Id(userId);
    }
}
