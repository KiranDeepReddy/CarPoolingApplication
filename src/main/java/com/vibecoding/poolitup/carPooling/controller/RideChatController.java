package com.vibecoding.poolitup.carPooling.controller;

import com.vibecoding.poolitup.carPooling.model.Ride;
import com.vibecoding.poolitup.carPooling.model.RideChat;
import com.vibecoding.poolitup.carPooling.model.User;
import com.vibecoding.poolitup.carPooling.service.RideChatService;
import com.vibecoding.poolitup.carPooling.service.RideService;
import com.vibecoding.poolitup.carPooling.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/chats")
@CrossOrigin(origins = "*")
public class RideChatController {

    @Autowired
    private RideChatService rideChatService;

    @Autowired
    private UserService userService;

    @Autowired
    private RideService rideService;

    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody Map<String, Object> request, Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> senderOpt = userService.findByUsername(username);
            
            if (senderOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            Long rideId = Long.valueOf(request.get("rideId").toString());
            Long receiverId = Long.valueOf(request.get("receiverId").toString());
            String message = request.get("message").toString();
            
            Optional<Ride> rideOpt = rideService.getRideById(rideId);
            Optional<User> receiverOpt = userService.findById(receiverId);
            
            if (rideOpt.isEmpty() || receiverOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Ride or receiver not found");
            }
            
            RideChat chat = rideChatService.sendMessage(rideOpt.get(), senderOpt.get(), receiverOpt.get(), message);
            return ResponseEntity.ok(chat);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/ride/{rideId}")
    public ResponseEntity<List<RideChat>> getChatsByRide(@PathVariable Long rideId, Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            List<RideChat> chats = rideChatService.getChatsByRideAndUser(rideId, userOpt.get().getId());
            return ResponseEntity.ok(chats);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/unread")
    public ResponseEntity<List<RideChat>> getUnreadChats(Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            List<RideChat> chats = rideChatService.getUnreadChats(userOpt.get().getId());
            return ResponseEntity.ok(chats);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<Map<String, Object>>> getConversations(Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            List<Map<String, Object>> conversations = rideChatService.getConversations(userOpt.get().getId());
            return ResponseEntity.ok(conversations);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{chatId}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long chatId, Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            rideChatService.markAsRead(chatId, userOpt.get().getId());
            return ResponseEntity.ok().body("Message marked as read");
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error marking message as read");
        }
    }
}
