package com.vibecoding.poolitup.carPooling.controller;

import com.vibecoding.poolitup.carPooling.model.Notification;
import com.vibecoding.poolitup.carPooling.model.User;
import com.vibecoding.poolitup.carPooling.service.NotificationService;
import com.vibecoding.poolitup.carPooling.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<Notification>> getNotifications(Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            List<Notification> notifications = notificationService.getUserNotifications(userOpt.get().getId());
            return ResponseEntity.ok(notifications);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/unread")
    public ResponseEntity<List<Notification>> getUnreadNotifications(Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            List<Notification> notifications = notificationService.getUnreadNotifications(userOpt.get().getId());
            return ResponseEntity.ok(notifications);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/unread/count")
    public ResponseEntity<Long> getUnreadCount(Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            long count = notificationService.getUnreadCount(userOpt.get().getId());
            return ResponseEntity.ok(count);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{notificationId}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long notificationId, Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            if (notificationService.markAsRead(notificationId, userOpt.get().getId())) {
                return ResponseEntity.ok().body("Notification marked as read");
            } else {
                return ResponseEntity.badRequest().body("Failed to mark notification as read");
            }
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error marking notification as read");
        }
    }

    @PostMapping("/read-all")
    public ResponseEntity<?> markAllAsRead(Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            notificationService.markAllAsRead(userOpt.get().getId());
            return ResponseEntity.ok().body("All notifications marked as read");
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error marking notifications as read");
        }
    }
}
