package com.vibecoding.poolitup.carPooling.service;

import com.vibecoding.poolitup.carPooling.model.Ride;
import com.vibecoding.poolitup.carPooling.model.RideChat;
import com.vibecoding.poolitup.carPooling.model.User;
import com.vibecoding.poolitup.carPooling.repository.RideChatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RideChatService {

    @Autowired
    private RideChatRepository rideChatRepository;

    public RideChat sendMessage(Ride ride, User sender, User receiver, String message) {
        RideChat chat = new RideChat(ride, sender, receiver, message);
        return rideChatRepository.save(chat);
    }

    public List<RideChat> getChatsByRideAndUser(Long rideId, Long userId) {
        return rideChatRepository.findChatsByRideAndUser(rideId, userId);
    }

    public List<RideChat> getAllChatsForRide(Long rideId) {
        return rideChatRepository.findByRideIdOrderBySentAtAsc(rideId);
    }

    public long getUnreadChatsCount(Long userId) {
        return rideChatRepository.countUnreadChatsByUser(userId);
    }

    public List<RideChat> getUnreadChats(Long userId) {
        return rideChatRepository.findUnreadChatsByUser(userId);
    }

    public void markAsRead(Long chatId, Long userId) {
        Optional<RideChat> chatOpt = rideChatRepository.findById(chatId);
        if (chatOpt.isPresent()) {
            RideChat chat = chatOpt.get();
            if (chat.getReceiver().getId().equals(userId)) {
                chat.setRead(true);
                rideChatRepository.save(chat);
            }
        }
    }

    public void markAllAsRead(Long rideId, Long userId) {
        List<RideChat> chats = rideChatRepository.findChatsByRideAndUser(rideId, userId);
        for (RideChat chat : chats) {
            if (chat.getReceiver().getId().equals(userId) && !chat.isRead()) {
                chat.setRead(true);
            }
        }
        rideChatRepository.saveAll(chats);
    }

    public List<Map<String, Object>> getConversations(Long userId) {
        List<RideChat> allChats = rideChatRepository.findChatsByUser(userId);
        
        // Group chats by ride and other participant
        Map<String, List<RideChat>> groupedChats = allChats.stream()
            .collect(Collectors.groupingBy(chat -> {
                Long otherUserId = chat.getSender().getId().equals(userId) 
                    ? chat.getReceiver().getId() 
                    : chat.getSender().getId();
                return chat.getRide().getId() + "_" + otherUserId;
            }));

        List<Map<String, Object>> conversations = new ArrayList<>();
        
        for (Map.Entry<String, List<RideChat>> entry : groupedChats.entrySet()) {
            List<RideChat> chats = entry.getValue();
            if (!chats.isEmpty()) {
                RideChat latestChat = chats.get(chats.size() - 1);
                
                // Determine the other user
                User otherUser = latestChat.getSender().getId().equals(userId) 
                    ? latestChat.getReceiver() 
                    : latestChat.getSender();
                
                Map<String, Object> conversation = new HashMap<>();
                conversation.put("rideId", latestChat.getRide().getId());
                conversation.put("otherUserId", otherUser.getId());
                conversation.put("otherUserName", otherUser.getFullName());
                conversation.put("rideOrigin", latestChat.getRide().getOrigin());
                conversation.put("rideDestination", latestChat.getRide().getDestination());
                conversation.put("lastMessage", latestChat.getMessage());
                conversation.put("lastMessageTime", latestChat.getSentAt());
                
                conversations.add(conversation);
            }
        }
        
        // Sort by last message time
        conversations.sort((a, b) -> {
            Date timeA = (Date) a.get("lastMessageTime");
            Date timeB = (Date) b.get("lastMessageTime");
            return timeB.compareTo(timeA);
        });
        
        return conversations;
    }
}
