package com.vibecoding.poolitup.carPooling.repository;

import com.vibecoding.poolitup.carPooling.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId ORDER BY b.bookingTime DESC")
    List<Booking> findByUserIdOrderByBookingTimeDesc(@Param("userId") Long userId);

    @Query("SELECT b FROM Booking b WHERE b.ride.id = :rideId AND b.status = 'CONFIRMED'")
    List<Booking> findConfirmedBookingsByRideId(@Param("rideId") Long rideId);

    @Query("SELECT COALESCE(SUM(b.seatsBooked), 0) FROM Booking b WHERE b.ride.id = :rideId AND b.status = 'CONFIRMED'")
    int getTotalBookedSeats(@Param("rideId") Long rideId);

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.user.id = :userId AND b.ride.id = :rideId AND b.status = 'CONFIRMED'")
    boolean hasUserBookedRide(@Param("userId") Long userId, @Param("rideId") Long rideId);

    @Query("SELECT b FROM Booking b WHERE b.ride.user.id = :rideOwnerId AND b.status = 'PENDING' ORDER BY b.bookingTime DESC")
    List<Booking> findPendingBookingsForRideOwner(@Param("rideOwnerId") Long rideOwnerId);

    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId AND b.status IN ('PENDING', 'CONFIRMED') ORDER BY b.bookingTime DESC")
    List<Booking> findActiveBookingsByUserId(@Param("userId") Long userId);
}
