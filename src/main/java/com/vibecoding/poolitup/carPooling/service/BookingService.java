package com.vibecoding.poolitup.carPooling.service;

import com.vibecoding.poolitup.carPooling.model.Booking;
import com.vibecoding.poolitup.carPooling.model.Ride;
import com.vibecoding.poolitup.carPooling.model.User;
import com.vibecoding.poolitup.carPooling.repository.BookingRepository;
import com.vibecoding.poolitup.carPooling.repository.RideRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private RideService rideService;

    @Transactional
    public Booking bookRide(Long rideId, User user, int seatsRequested) throws Exception {
        return bookRide(rideId, user, seatsRequested, null, null);
    }

    @Transactional
    public Booking bookRide(Long rideId, User user, int seatsRequested, String pickupLocation, String dropLocation) throws Exception {
        Optional<Ride> rideOpt = rideRepository.findById(rideId);
        
        if (rideOpt.isEmpty()) {
            throw new Exception("Ride not found");
        }
        
        Ride ride = rideOpt.get();
        
        // Check if user is trying to book their own ride
        if (ride.getUser().getId().equals(user.getId())) {
            throw new Exception("You cannot book your own ride");
        }

        // Validate intermediate stops if provided
        if (pickupLocation != null && dropLocation != null) {
            boolean isValid = rideService.isValidIntermediateBooking(rideId, pickupLocation, dropLocation);
            if (!isValid) {
                throw new Exception("Invalid pickup/drop locations for this route");
            }
        }
        
        // Check if user has already booked this ride (Allow multiple bookings)
        boolean hasExistingBooking = bookingRepository.hasUserBookedRide(user.getId(), rideId);
        
        // Check available seats (only count confirmed bookings)
        int bookedSeats = bookingRepository.getTotalBookedSeats(rideId);
        int availableSeats = ride.getAvailableSeats() - bookedSeats;
        
        if (seatsRequested > availableSeats) {
            throw new Exception("Not enough seats available. Only " + availableSeats + " seats left");
        }
        
        // Create booking with PENDING status
        Booking booking = new Booking(ride, user, seatsRequested);
        booking.setPickupLocation(pickupLocation != null ? pickupLocation : ride.getOrigin());
        booking.setDropLocation(dropLocation != null ? dropLocation : ride.getDestination());
        booking = bookingRepository.save(booking);
        
        // Create notification for ride owner
        notificationService.createBookingRequestNotification(booking, hasExistingBooking);
        
        return booking;
    }

    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByBookingTimeDesc(userId);
    }

    public List<Booking> getRideBookings(Long rideId) {
        return bookingRepository.findConfirmedBookingsByRideId(rideId);
    }

    @Transactional
    public boolean cancelBooking(Long bookingId, Long userId) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            
            // Check if the user owns this booking
            if (booking.getUser().getId().equals(userId)) {
                booking.setStatus(Booking.BookingStatus.CANCELLED);
                bookingRepository.save(booking);
                return true;
            }
        }
        
        return false;
    }

    public int getAvailableSeats(Long rideId) {
        Optional<Ride> rideOpt = rideRepository.findById(rideId);
        if (rideOpt.isPresent()) {
            Ride ride = rideOpt.get();
            int bookedSeats = bookingRepository.getTotalBookedSeats(rideId);
            return ride.getAvailableSeats() - bookedSeats;
        }
        return 0;
    }

    @Transactional
    public boolean confirmBooking(Long bookingId, Long rideOwnerId) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            
            // Check if the user owns the ride
            if (booking.getRide().getUser().getId().equals(rideOwnerId)) {
                booking.setStatus(Booking.BookingStatus.CONFIRMED);
                bookingRepository.save(booking);
                
                // Create confirmation notification for passenger
                notificationService.createBookingConfirmationNotification(booking);
                
                return true;
            }
        }
        
        return false;
    }

    @Transactional
    public boolean rejectBooking(Long bookingId, Long rideOwnerId, String reason) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            
            // Check if the user owns the ride
            if (booking.getRide().getUser().getId().equals(rideOwnerId)) {
                booking.setStatus(Booking.BookingStatus.REJECTED);
                bookingRepository.save(booking);
                
                // Create rejection notification for passenger
                notificationService.createBookingRejectionNotification(booking, reason);
                
                return true;
            }
        }
        
        return false;
    }

    public List<Booking> getPendingBookingsForMyRides(Long userId) {
        return bookingRepository.findPendingBookingsForRideOwner(userId);
    }
}
