package com.example.chatbot.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    private final Client client;
    private final String model = "gemini-2.5-flash";

    public GeminiService(Client client) {
        this.client = client;
    }
    public String generateText(String prompt) {
        try {
            GenerateContentResponse response = client.models.generateContent(model, prompt, null);
            return response.text();
        } catch (Exception e) {
            e.printStackTrace();
            return "Sorry — failed to get response from Gemini: " + e.getMessage();
        }
    }
}
