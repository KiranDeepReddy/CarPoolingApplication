package com.vibecoding.poolitup.carPooling.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Service
public class ChatbotService {
    public String askChatbot(String question) {
        RestTemplate restTemplate = new RestTemplate();
        String url = "http://localhost:5000/ask";
        Map<String, String> req = new HashMap<>();
        req.put("question", question);
        try {
            return restTemplate.postForObject(url, req, String.class);
        } catch (Exception e) {
            return "Sorry, the chatbot service is currently unavailable.";
        }
    }
}
