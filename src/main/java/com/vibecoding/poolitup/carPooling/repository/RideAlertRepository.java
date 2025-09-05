package com.vibecoding.poolitup.carPooling.repository;

import com.vibecoding.poolitup.carPooling.model.RideAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RideAlertRepository extends JpaRepository<RideAlert, Long> {

    @Query("SELECT ra FROM RideAlert ra WHERE ra.user.id = :userId AND ra.isActive = true ORDER BY ra.createdAt DESC")
    List<RideAlert> findActiveAlertsByUserId(@Param("userId") Long userId);

    @Query("SELECT ra FROM RideAlert ra WHERE ra.origin = :origin AND ra.destination = :destination AND ra.isActive = true")
    List<RideAlert> findActiveAlertsByRoute(@Param("origin") String origin, @Param("destination") String destination);

    @Query("SELECT COUNT(ra) > 0 FROM RideAlert ra WHERE ra.user.id = :userId AND ra.origin = :origin AND ra.destination = :destination AND ra.isActive = true")
    boolean hasActiveAlertForRoute(@Param("userId") Long userId, @Param("origin") String origin, @Param("destination") String destination);

    @Query("SELECT ra FROM RideAlert ra WHERE ra.isActive = true ORDER BY ra.createdAt DESC")
    List<RideAlert> findAllActiveAlerts();
}
