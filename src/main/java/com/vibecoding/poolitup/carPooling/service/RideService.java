package com.vibecoding.poolitup.carPooling.service;

import com.vibecoding.poolitup.carPooling.model.Ride;
import com.vibecoding.poolitup.carPooling.repository.RideRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

@Service
public class RideService {

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private RideAlertService rideAlertService;

    public Ride createRide(Ride ride) {
        Ride savedRide = rideRepository.save(ride);
        // Notify users who have alerts for this route
        rideAlertService.notifyUsersAboutNewRide(savedRide);
        return savedRide;
    }

    public List<Ride> findAvailableRides(String origin, String destination) {
        return rideRepository.findAvailableRides(origin, destination, LocalDateTime.now());
    }

    public List<Ride> getMyRides(Long userId) {
        return rideRepository.findByUserIdOrderByDepartureTimeDesc(userId);
    }

    public Optional<Ride> getRideById(Long id) {
        return rideRepository.findById(id);
    }

    public boolean deleteRide(Long rideId, Long userId) {
        Optional<Ride> rideOpt = rideRepository.findById(rideId);
        if (rideOpt.isPresent()) {
            Ride ride = rideOpt.get();
            // Check if the user owns this ride
            if (ride.getUser().getId().equals(userId)) {
                rideRepository.delete(ride);
                return true;
            }
        }
        return false;
    }

    public Ride updateRide(Ride ride) {
        return rideRepository.save(ride);
    }

    public List<Ride> getAllUpcomingRides() {
        return rideRepository.findUpcomingRides(LocalDateTime.now());
    }

    // Find rides that match origin/destination or have intermediate stops
    public List<Ride> findRidesWithIntermediateStops(String origin, String destination) {
        return findRidesWithDateFlexibility(origin, destination, null, 0);
    }

    // Find rides with date flexibility and intermediate stops
    public List<Ride> findRidesWithDateFlexibility(String origin, String destination, LocalDateTime travelDate, int daysFlex) {
        List<Ride> allRides;
        
        if (travelDate != null && daysFlex >= 0) {
            // Calculate date range
            LocalDateTime startDate = travelDate.minusDays(daysFlex);
            LocalDateTime endDate = travelDate.plusDays(daysFlex).plusHours(23).plusMinutes(59);
            allRides = rideRepository.findRidesInDateRange(startDate, endDate);
        } else {
            allRides = rideRepository.findUpcomingRides(LocalDateTime.now());
        }
        
        List<Ride> matchingRides = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();

        for (Ride ride : allRides) {
            if (ride.getAvailableSeats() > 0) {
                // Check exact origin/destination match
                if (ride.getOrigin().equalsIgnoreCase(origin) && ride.getDestination().equalsIgnoreCase(destination)) {
                    matchingRides.add(ride);
                    continue;
                }

                // Check intermediate stops and partial routes
                if (matchesRouteWithStops(ride, origin, destination, objectMapper)) {
                    matchingRides.add(ride);
                }
            }
        }

        return matchingRides;
    }

    private boolean matchesRouteWithStops(Ride ride, String origin, String destination, ObjectMapper objectMapper) {
        try {
            // Create full route: origin -> stops -> destination
            List<String> fullRoute = new ArrayList<>();
            fullRoute.add(ride.getOrigin().toLowerCase());
            
            if (ride.getRouteStops() != null && !ride.getRouteStops().isEmpty()) {
                List<String> stops = objectMapper.readValue(ride.getRouteStops(), new TypeReference<List<String>>() {});
                for (String stop : stops) {
                    fullRoute.add(stop.toLowerCase());
                }
            }
            
            fullRoute.add(ride.getDestination().toLowerCase());

            // Check if user's origin and destination are in the route and in correct order
            int originIndex = -1;
            int destinationIndex = -1;

            for (int i = 0; i < fullRoute.size(); i++) {
                if (fullRoute.get(i).equals(origin.toLowerCase()) && originIndex == -1) {
                    originIndex = i;
                }
                if (fullRoute.get(i).equals(destination.toLowerCase()) && originIndex != -1) {
                    destinationIndex = i;
                    break;
                }
            }

            return originIndex != -1 && destinationIndex != -1 && destinationIndex > originIndex;
        } catch (Exception e) {
            System.err.println("Error parsing route stops for ride " + ride.getId() + ": " + e.getMessage());
            return false;
        }
    }

    // Check if a booking request is valid for intermediate stops
    public boolean isValidIntermediateBooking(Long rideId, String pickupLocation, String dropLocation) {
        Optional<Ride> rideOpt = getRideById(rideId);
        if (rideOpt.isEmpty()) {
            return false;
        }

        Ride ride = rideOpt.get();
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            List<String> fullRoute = new ArrayList<>();
            fullRoute.add(ride.getOrigin().toLowerCase());
            
            if (ride.getRouteStops() != null && !ride.getRouteStops().isEmpty()) {
                List<String> stops = objectMapper.readValue(ride.getRouteStops(), new TypeReference<List<String>>() {});
                for (String stop : stops) {
                    fullRoute.add(stop.toLowerCase());
                }
            }
            
            fullRoute.add(ride.getDestination().toLowerCase());

            int pickupIndex = -1;
            int dropIndex = -1;

            for (int i = 0; i < fullRoute.size(); i++) {
                if (fullRoute.get(i).equals(pickupLocation.toLowerCase()) && pickupIndex == -1) {
                    pickupIndex = i;
                }
                if (fullRoute.get(i).equals(dropLocation.toLowerCase()) && pickupIndex != -1) {
                    dropIndex = i;
                    break;
                }
            }

            return pickupIndex != -1 && dropIndex != -1 && dropIndex > pickupIndex;
        } catch (Exception e) {
            System.err.println("Error validating intermediate booking: " + e.getMessage());
            return false;
        }
    }
}
