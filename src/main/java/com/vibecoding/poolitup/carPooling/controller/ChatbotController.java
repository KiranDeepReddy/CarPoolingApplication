package com.vibecoding.poolitup.carPooling.controller;

import com.vibecoding.poolitup.carPooling.service.ChatbotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {
    @Autowired
    private ChatbotService chatbotService;

    @PostMapping
    public ResponseEntity<String> ask(@RequestBody Map<String, String> payload) {
        String question = payload.get("question");
        String answer = chatbotService.askChatbot(question);
        return ResponseEntity.ok(answer);
    }
}
