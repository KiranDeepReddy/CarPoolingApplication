package com.vibecoding.poolitup.carPooling.controller;

import com.vibecoding.poolitup.carPooling.model.RideAlert;
import com.vibecoding.poolitup.carPooling.model.User;
import com.vibecoding.poolitup.carPooling.service.RideAlertService;
import com.vibecoding.poolitup.carPooling.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/alerts")
@CrossOrigin(origins = "*")
public class RideAlertController {

    @Autowired
    private RideAlertService rideAlertService;

    @Autowired
    private UserService userService;

    @PostMapping("/create")
    public ResponseEntity<?> createAlert(@RequestBody Map<String, String> request, Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            String origin = request.get("origin");
            String destination = request.get("destination");
            
            RideAlert alert = rideAlertService.createAlert(userOpt.get(), origin, destination);
            return ResponseEntity.ok(alert);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/my")
    public ResponseEntity<List<RideAlert>> getMyAlerts(Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            List<RideAlert> alerts = rideAlertService.getUserAlerts(userOpt.get().getId());
            return ResponseEntity.ok(alerts);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{alertId}/deactivate")
    public ResponseEntity<?> deactivateAlert(@PathVariable Long alertId, Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            if (rideAlertService.deactivateAlert(alertId, userOpt.get().getId())) {
                return ResponseEntity.ok().body("Alert deactivated successfully");
            } else {
                return ResponseEntity.badRequest().body("Failed to deactivate alert");
            }
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error deactivating alert");
        }
    }
}
