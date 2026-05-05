package com.codesage.analysis.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

@Service
public class GeminiAnalysisService {

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @KafkaListener(topics = "review-requests", groupId = "analysis-group")
    public void consumeReviewRequest(String payload) {
        System.out.println("Received code for analysis.");
        
        String[] parts = payload.split(":::", 2);
        if (parts.length != 2) return;
        
        String reviewId = parts[0];
        String code = parts[1];
        
        String prompt = "Please review this code for bugs and best practices: " + code;
        
        // Escape quotes and newlines for valid JSON
        String escapedPrompt = prompt.replace("\"", "\\\"").replace("\n", "\\n");
        String requestBody = String.format("{\"contents\":[{\"parts\":[{\"text\":\"%s\"}]}]}", escapedPrompt);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);
        
        try {
            // Uncomment to use real Gemini API when key is valid
            // String url = geminiApiUrl + "?key=" + geminiApiKey;
            // String response = restTemplate.postForObject(url, request, String.class);
            
            // Mocking response for demo
            String response = "Mock Gemini Review: Code looks good, but consider adding more comments and handling edge cases!";
            
            // Send back to notification topic with ID
            kafkaTemplate.send("review-results", reviewId, reviewId + ":::" + response);
            System.out.println("Analysis complete, sent to review-results topic for ID: " + reviewId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
