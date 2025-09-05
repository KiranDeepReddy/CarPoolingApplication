package com.vibecoding.poolitup.carPooling.controller;

import com.vibecoding.poolitup.carPooling.model.Booking;
import com.vibecoding.poolitup.carPooling.model.User;
import com.vibecoding.poolitup.carPooling.service.BookingService;
import com.vibecoding.poolitup.carPooling.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserService userService;

    @PostMapping("/book")
    public ResponseEntity<?> bookRide(@RequestBody Map<String, Object> request, Authentication authentication) {
        try {
            // Get current user
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            Long rideId = Long.valueOf(request.get("rideId").toString());
            int seatsRequested = Integer.parseInt(request.get("seatsRequested").toString());
            String pickupLocation = request.containsKey("pickupLocation") ? request.get("pickupLocation").toString() : null;
            String dropLocation = request.containsKey("dropLocation") ? request.get("dropLocation").toString() : null;
            
            Booking booking = bookingService.bookRide(rideId, userOpt.get(), seatsRequested, pickupLocation, dropLocation);
            return ResponseEntity.ok(booking);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/my")
    public ResponseEntity<List<Booking>> getMyBookings(Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            List<Booking> bookings = bookingService.getUserBookings(userOpt.get().getId());
            return ResponseEntity.ok(bookings);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long bookingId, Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            if (bookingService.cancelBooking(bookingId, userOpt.get().getId())) {
                return ResponseEntity.ok().body("Booking cancelled successfully");
            } else {
                return ResponseEntity.badRequest().body("Failed to cancel booking");
            }
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error cancelling booking");
        }
    }

    @GetMapping("/ride/{rideId}")
    public ResponseEntity<List<Booking>> getRideBookings(@PathVariable Long rideId) {
        try {
            List<Booking> bookings = bookingService.getRideBookings(rideId);
            return ResponseEntity.ok(bookings);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/ride/{rideId}/available-seats")
    public ResponseEntity<Integer> getAvailableSeats(@PathVariable Long rideId) {
        try {
            int availableSeats = bookingService.getAvailableSeats(rideId);
            return ResponseEntity.ok(availableSeats);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{bookingId}/confirm")
    public ResponseEntity<?> confirmBooking(@PathVariable Long bookingId, Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            if (bookingService.confirmBooking(bookingId, userOpt.get().getId())) {
                return ResponseEntity.ok().body("Booking confirmed successfully");
            } else {
                return ResponseEntity.badRequest().body("Failed to confirm booking");
            }
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error confirming booking");
        }
    }

    @PostMapping("/{bookingId}/reject")
    public ResponseEntity<?> rejectBooking(@PathVariable Long bookingId, 
                                         @RequestBody(required = false) Map<String, String> request,
                                         Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            String reason = request != null ? request.get("reason") : null;
            
            if (bookingService.rejectBooking(bookingId, userOpt.get().getId(), reason)) {
                return ResponseEntity.ok().body("Booking rejected successfully");
            } else {
                return ResponseEntity.badRequest().body("Failed to reject booking");
            }
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error rejecting booking");
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<List<Booking>> getPendingBookings(Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            List<Booking> bookings = bookingService.getPendingBookingsForMyRides(userOpt.get().getId());
            return ResponseEntity.ok(bookings);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
