package com.f1app.guest_management.repository;

import com.f1app.guest_management.model.Guest;
import com.f1app.guest_management.model.Guest.GuestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface GuestRepository extends JpaRepository<Guest, Long> {
    
    List<Guest> findByStatus(GuestStatus status);
    
    List<Guest> findByEmailContainingIgnoreCase(String email);
    
    List<Guest> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);
    
    @Query("SELECT g FROM Guest g WHERE g.checkInTime BETWEEN :startDate AND :endDate")
    List<Guest> findGuestsByCheckInDateRange(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(g) FROM Guest g WHERE g.status = :status")
    long countByStatus(@Param("status") GuestStatus status);
    
    List<Guest> findByCreatedBy_Id(Long userId);
}
