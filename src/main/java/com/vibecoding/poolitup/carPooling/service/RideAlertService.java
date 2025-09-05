package com.vibecoding.poolitup.carPooling.service;

import com.vibecoding.poolitup.carPooling.model.Ride;
import com.vibecoding.poolitup.carPooling.model.RideAlert;
import com.vibecoding.poolitup.carPooling.model.User;
import com.vibecoding.poolitup.carPooling.model.Notification;
import com.vibecoding.poolitup.carPooling.repository.RideAlertRepository;
import com.vibecoding.poolitup.carPooling.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

@Service
public class RideAlertService {

    @Autowired
    private RideAlertRepository rideAlertRepository;

    @Autowired
    private NotificationService notificationService;

    public RideAlert createAlert(User user, String origin, String destination) throws Exception {
        // Check if user already has an active alert for this route
        if (rideAlertRepository.hasActiveAlertForRoute(user.getId(), origin, destination)) {
            throw new Exception("You already have an active alert for this route");
        }

        RideAlert alert = new RideAlert(user, origin, destination);
        return rideAlertRepository.save(alert);
    }

    public List<RideAlert> getUserAlerts(Long userId) {
        return rideAlertRepository.findActiveAlertsByUserId(userId);
    }

    public boolean deactivateAlert(Long alertId, Long userId) {
        Optional<RideAlert> alertOpt = rideAlertRepository.findById(alertId);
        if (alertOpt.isPresent()) {
            RideAlert alert = alertOpt.get();
            // Check if the user owns this alert
            if (alert.getUser().getId().equals(userId)) {
                alert.setActive(false);
                rideAlertRepository.save(alert);
                return true;
            }
        }
        return false;
    }

    public void notifyUsersAboutNewRide(Ride ride) {
        // Get all active alerts to check against the ride's route
        List<RideAlert> allActiveAlerts = rideAlertRepository.findAllActiveAlerts();
        List<RideAlert> matchingAlerts = new ArrayList<>();
        
        // Build the full route for the ride
        List<String> rideRoute = buildFullRoute(ride);
        
        // Check each alert to see if it matches any part of the ride's route
        for (RideAlert alert : allActiveAlerts) {
            // Don't notify the ride creator about their own ride
            if (!alert.getUser().getId().equals(ride.getUser().getId())) {
                if (alertMatchesRideRoute(alert, rideRoute)) {
                    matchingAlerts.add(alert);
                }
            }
        }
        
        // Send notifications to matching alerts
        for (RideAlert alert : matchingAlerts) {
            // Update last notification time
            alert.setLastNotificationSent(LocalDateTime.now());
            rideAlertRepository.save(alert);
            
            // Create notification for the user
            createRideAvailableNotification(alert, ride);
            
            System.out.println("Notified user " + alert.getUser().getUsername() + 
                             " about new ride from " + ride.getOrigin() + " to " + ride.getDestination() +
                             " (alert route: " + alert.getOrigin() + " to " + alert.getDestination() + ")");
        }
    }

    private List<String> buildFullRoute(Ride ride) {
        List<String> fullRoute = new ArrayList<>();
        fullRoute.add(ride.getOrigin().toLowerCase());
        
        if (ride.getRouteStops() != null && !ride.getRouteStops().isEmpty()) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                List<String> stops = objectMapper.readValue(ride.getRouteStops(), new TypeReference<List<String>>() {});
                for (String stop : stops) {
                    fullRoute.add(stop.toLowerCase());
                }
            } catch (Exception e) {
                System.err.println("Error parsing route stops: " + e.getMessage());
            }
        }
        
        fullRoute.add(ride.getDestination().toLowerCase());
        return fullRoute;
    }

    private boolean alertMatchesRideRoute(RideAlert alert, List<String> rideRoute) {
        String alertOrigin = alert.getOrigin().toLowerCase();
        String alertDestination = alert.getDestination().toLowerCase();
        
        // Find the indices of alert origin and destination in the ride route
        int originIndex = -1;
        int destinationIndex = -1;
        
        for (int i = 0; i < rideRoute.size(); i++) {
            if (rideRoute.get(i).equals(alertOrigin) && originIndex == -1) {
                originIndex = i;
            }
            if (rideRoute.get(i).equals(alertDestination) && originIndex != -1) {
                destinationIndex = i;
                break;
            }
        }
        
        // Alert matches if both origin and destination are found in correct order
        return originIndex != -1 && destinationIndex != -1 && destinationIndex > originIndex;
    }

    private void createRideAvailableNotification(RideAlert alert, Ride ride) {
        String title = "🚗 Ride Available for Your Alert!";
        
        // Check if this is an exact match or via route match
        boolean isExactMatch = ride.getOrigin().equalsIgnoreCase(alert.getOrigin()) && 
                              ride.getDestination().equalsIgnoreCase(alert.getDestination());
        
        String routeInfo = isExactMatch ? 
            String.format("from %s to %s", ride.getOrigin(), ride.getDestination()) :
            String.format("from %s to %s (via route: %s → %s)", 
                alert.getOrigin(), alert.getDestination(), ride.getOrigin(), ride.getDestination());
        
        String message = String.format(
            "Great news! A new ride is available for your route %s.\n\n" +
            "📅 Departure: %s\n" +
            "👤 Driver: %s\n" +
            "💺 Available Seats: %d\n" +
            "%s" +
            "%s" +
            "📞 Contact: %s | %s\n\n" +
            "Book now before seats fill up!",
            routeInfo,
            ride.getDepartureTime().toString(),
            ride.getUser().getFullName(),
            ride.getAvailableSeats(),
            ride.getPrice() != null ? String.format("💰 Price: $%.2f %s\n", 
                ride.getPrice(), 
                ride.getPriceType() == Ride.PriceType.PER_PERSON ? "(per person)" : "(total split)") : "",
            ride.getRouteStops() != null && !ride.getRouteStops().isEmpty() ? 
                String.format("🛣️ Full Route: %s\n", getFormattedRoute(ride)) : "",
            ride.getUser().getEmail(),
            ride.getUser().getPhoneNumber() != null ? ride.getUser().getPhoneNumber() : "Not provided"
        );
        
        notificationService.createRideAlertNotification(alert.getUser(), ride, title, message);
    }

    private String getFormattedRoute(Ride ride) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            List<String> stops = objectMapper.readValue(ride.getRouteStops(), new TypeReference<List<String>>() {});
            
            StringBuilder route = new StringBuilder(ride.getOrigin());
            for (String stop : stops) {
                route.append(" → ").append(stop);
            }
            route.append(" → ").append(ride.getDestination());
            
            return route.toString();
        } catch (Exception e) {
            return ride.getOrigin() + " → " + ride.getDestination();
        }
    }

    public List<RideAlert> getAlertsForRoute(String origin, String destination) {
        return rideAlertRepository.findActiveAlertsByRoute(origin, destination);
    }
}
