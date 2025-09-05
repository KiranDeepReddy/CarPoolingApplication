package com.vibecoding.poolitup.carPooling.service;

import com.vibecoding.poolitup.carPooling.model.Booking;
import com.vibecoding.poolitup.carPooling.model.Notification;
import com.vibecoding.poolitup.carPooling.model.Ride;
import com.vibecoding.poolitup.carPooling.model.User;
import com.vibecoding.poolitup.carPooling.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public void createBookingRequestNotification(Booking booking, boolean isRepeatBooking) {
        User rideOwner = booking.getRide().getUser();
        User passenger = booking.getUser();
        
        String title = isRepeatBooking ? "Additional Booking Request" : "New Booking Request";
        String message;
        
        if (isRepeatBooking) {
            message = String.format(
                "%s (%s) wants to book %d more seat(s) for your ride from %s to %s on %s. " +
                "This passenger has already booked this ride before. " +
                "Contact: %s | Phone: %s",
                passenger.getFullName(),
                passenger.getUsername(),
                booking.getSeatsBooked(),
                booking.getRide().getOrigin(),
                booking.getRide().getDestination(),
                booking.getRide().getDepartureTime().toString(),
                passenger.getEmail(),
                passenger.getPhoneNumber() != null ? passenger.getPhoneNumber() : "Not provided"
            );
        } else {
            message = String.format(
                "%s (%s) wants to book %d seat(s) for your ride from %s to %s on %s. " +
                "Contact: %s | Phone: %s",
                passenger.getFullName(),
                passenger.getUsername(),
                booking.getSeatsBooked(),
                booking.getRide().getOrigin(),
                booking.getRide().getDestination(),
                booking.getRide().getDepartureTime().toString(),
                passenger.getEmail(),
                passenger.getPhoneNumber() != null ? passenger.getPhoneNumber() : "Not provided"
            );
        }
        
        Notification notification = new Notification(
            rideOwner, 
            booking,
            title, 
            message, 
            Notification.NotificationType.BOOKING_REQUEST
        );
        
        notificationRepository.save(notification);
    }

    // Keep the original method for backward compatibility
    public void createBookingRequestNotification(Booking booking) {
        createBookingRequestNotification(booking, false);
    }

    public void createBookingConfirmationNotification(Booking booking) {
        User passenger = booking.getUser();
        
        String title = "Booking Confirmed";
        String message = String.format(
            "Your booking for %d seat(s) on the ride from %s to %s has been confirmed. " +
            "Contact ride owner: %s | Phone: %s",
            booking.getSeatsBooked(),
            booking.getRide().getOrigin(),
            booking.getRide().getDestination(),
            booking.getRide().getUser().getEmail(),
            booking.getRide().getUser().getPhoneNumber() != null ? 
                booking.getRide().getUser().getPhoneNumber() : "Not provided"
        );
        
        Notification notification = new Notification(
            passenger,
            booking,
            title,
            message,
            Notification.NotificationType.BOOKING_CONFIRMED
        );
        
        notificationRepository.save(notification);
    }

    public void createBookingRejectionNotification(Booking booking, String reason) {
        User passenger = booking.getUser();
        
        String title = "Booking Rejected";
        String message = String.format(
            "Your booking for the ride from %s to %s has been rejected. " +
            "Reason: %s",
            booking.getRide().getOrigin(),
            booking.getRide().getDestination(),
            reason != null ? reason : "Not specified"
        );
        
        Notification notification = new Notification(
            passenger,
            booking,
            title,
            message,
            Notification.NotificationType.BOOKING_REJECTED
        );
        
        notificationRepository.save(notification);
    }

    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findUnreadByUserId(userId);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    public boolean markAsRead(Long notificationId, Long userId) {
        Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
        
        if (notificationOpt.isPresent()) {
            Notification notification = notificationOpt.get();
            
            // Check if the notification belongs to the user
            if (notification.getUser().getId().equals(userId)) {
                notification.setRead(true);
                notificationRepository.save(notification);
                return true;
            }
        }
        
        return false;
    }

    public void markAllAsRead(Long userId) {
        List<Notification> unreadNotifications = getUnreadNotifications(userId);
        
        for (Notification notification : unreadNotifications) {
            notification.setRead(true);
        }
        
        notificationRepository.saveAll(unreadNotifications);
    }

    public void createRideAlertNotification(User user, Ride ride, String title, String message) {
        Notification notification = new Notification(
            user, 
            null, // No specific booking for ride alerts
            title, 
            message, 
            Notification.NotificationType.RIDE_ALERT
        );
        
        // Add custom properties for ride details (you may need to add these fields to Notification model)
        notification.setRideOrigin(ride.getOrigin());
        notification.setRideDestination(ride.getDestination());
        
        notificationRepository.save(notification);
    }

    public Notification createNotification(User user, String title, String message) {
        Notification notification = new Notification(
            user,
            null,
            title,
            message,
            Notification.NotificationType.GENERAL
        );
        
        return notificationRepository.save(notification);
    }
}
