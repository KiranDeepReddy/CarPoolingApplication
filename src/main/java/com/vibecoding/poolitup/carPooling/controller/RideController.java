package com.vibecoding.poolitup.carPooling.controller;

import com.vibecoding.poolitup.carPooling.model.Ride;
import com.vibecoding.poolitup.carPooling.model.User;
import com.vibecoding.poolitup.carPooling.service.RideService;
import com.vibecoding.poolitup.carPooling.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/rides")
@CrossOrigin(origins = "*")
public class RideController {

    @Autowired
    private RideService rideService;

    @Autowired
    private UserService userService;

    @PostMapping("/create")
    public ResponseEntity<Ride> createRide(@RequestBody Ride ride, Authentication authentication) {
        try {
            // Check if authentication is null
            if (authentication == null) {
                System.out.println("Authentication is null");
                return ResponseEntity.status(401).build();
            }
            
            // Validate departure time is not in the past
            if (ride.getDepartureTime() != null && ride.getDepartureTime().isBefore(LocalDateTime.now())) {
                System.out.println("Departure time is in the past: " + ride.getDepartureTime());
                return ResponseEntity.badRequest().body(null);
            }
            
            // Get current user
            String username = authentication.getName();
            System.out.println("Creating ride for user: " + username);
            
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isPresent()) {
                ride.setUser(userOpt.get());
                Ride createdRide = rideService.createRide(ride);
                System.out.println("Ride created successfully with ID: " + createdRide.getId());
                return ResponseEntity.ok(createdRide);
            } else {
                System.out.println("User not found: " + username);
                return ResponseEntity.badRequest().build();
            }
        } catch (Exception e) {
            System.out.println("Error creating ride: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/find")
    public ResponseEntity<List<Ride>> findRides(@RequestParam String origin, @RequestParam String destination) {
        try {
            List<Ride> rides = rideService.findAvailableRides(origin, destination);
            return ResponseEntity.ok(rides);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/find-with-stops")
    public ResponseEntity<List<Ride>> findRidesWithStops(@RequestParam String origin, 
                                                        @RequestParam String destination,
                                                        @RequestParam(required = false) String travelDate,
                                                        @RequestParam(defaultValue = "0") int dateFlexibility) {
        try {
            LocalDateTime parsedDate = null;
            if (travelDate != null && !travelDate.isEmpty()) {
                parsedDate = LocalDateTime.parse(travelDate + "T00:00:00");
            }
            
            List<Ride> rides = rideService.findRidesWithDateFlexibility(origin, destination, parsedDate, dateFlexibility);
            return ResponseEntity.ok(rides);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/my")
    public ResponseEntity<List<Ride>> getMyRides(Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isPresent()) {
                List<Ride> rides = rideService.getMyRides(userOpt.get().getId());
                return ResponseEntity.ok(rides);
            } else {
                return ResponseEntity.badRequest().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRide(@PathVariable Long id, Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isPresent() && rideService.deleteRide(id, userOpt.get().getId())) {
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.status(403).build(); // Forbidden
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<Ride>> getAllUpcomingRides() {
        try {
            List<Ride> rides = rideService.getAllUpcomingRides();
            return ResponseEntity.ok(rides);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ride> getRideById(@PathVariable Long id, Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            Optional<Ride> rideOpt = rideService.getRideById(id);
            if (rideOpt.isPresent()) {
                Ride ride = rideOpt.get();
                // Check if the user owns this ride for editing
                if (ride.getUser().getId().equals(userOpt.get().getId())) {
                    return ResponseEntity.ok(ride);
                } else {
                    return ResponseEntity.status(403).build(); // Forbidden
                }
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Ride> updateRide(@PathVariable Long id, @RequestBody Ride updatedRide, Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            // Validate departure time is not in the past
            if (updatedRide.getDepartureTime() != null && updatedRide.getDepartureTime().isBefore(LocalDateTime.now())) {
                System.out.println("Departure time is in the past: " + updatedRide.getDepartureTime());
                return ResponseEntity.badRequest().body(null);
            }
            
            Optional<Ride> existingRideOpt = rideService.getRideById(id);
            if (existingRideOpt.isPresent()) {
                Ride existingRide = existingRideOpt.get();
                
                // Check if the user owns this ride
                if (!existingRide.getUser().getId().equals(userOpt.get().getId())) {
                    return ResponseEntity.status(403).build(); // Forbidden
                }
                
                // Update the ride fields
                existingRide.setOrigin(updatedRide.getOrigin());
                existingRide.setDestination(updatedRide.getDestination());
                existingRide.setDepartureTime(updatedRide.getDepartureTime());
                existingRide.setAvailableSeats(updatedRide.getAvailableSeats());
                existingRide.setPrice(updatedRide.getPrice());
                existingRide.setDescription(updatedRide.getDescription());
                existingRide.setVehicleNumber(updatedRide.getVehicleNumber());
                existingRide.setVehicleModel(updatedRide.getVehicleModel());
                existingRide.setVehicleColor(updatedRide.getVehicleColor());
                existingRide.setRouteStops(updatedRide.getRouteStops());
                existingRide.setPriceType(updatedRide.getPriceType());
                
                Ride savedRide = rideService.updateRide(existingRide);
                return ResponseEntity.ok(savedRide);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
