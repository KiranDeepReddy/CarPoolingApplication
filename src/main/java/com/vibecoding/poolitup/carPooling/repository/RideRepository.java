package com.vibecoding.poolitup.carPooling.repository;

import com.vibecoding.poolitup.carPooling.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {
    
    List<Ride> findByUserId(Long userId);
    
    @Query("SELECT r FROM Ride r WHERE r.origin LIKE %:origin% AND r.destination LIKE %:destination% AND r.departureTime > :now AND r.availableSeats > 0")
    List<Ride> findAvailableRides(@Param("origin") String origin, @Param("destination") String destination, @Param("now") LocalDateTime now);
    
    @Query("SELECT r FROM Ride r WHERE r.departureTime > :now ORDER BY r.departureTime ASC")
    List<Ride> findUpcomingRides(@Param("now") LocalDateTime now);
    
    @Query("SELECT r FROM Ride r WHERE r.user.id = :userId ORDER BY r.departureTime DESC")
    List<Ride> findByUserIdOrderByDepartureTimeDesc(@Param("userId") Long userId);
    
    @Query("SELECT r FROM Ride r WHERE r.departureTime BETWEEN :startDate AND :endDate AND r.availableSeats > 0 ORDER BY r.departureTime ASC")
    List<Ride> findRidesInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
