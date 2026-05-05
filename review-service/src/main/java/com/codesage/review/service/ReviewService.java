package com.codesage.review.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.util.UUID;
import com.codesage.review.repository.ReviewRepository;
import com.codesage.review.model.Review;

@Service
public class ReviewService {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ReviewRepository reviewRepository;

    @Cacheable(value = "code_reviews", key = "#codeSnippet.hashCode()")
    public String requestReview(String codeSnippet) {
        String reviewId = UUID.randomUUID().toString();
        
        // Save the request to MongoDB Database
        Review review = new Review(reviewId, codeSnippet, "PENDING");
        reviewRepository.save(review);
        
        // Payload using a simple delimiter for easier parsing in analysis-service
        String payload = reviewId + ":::" + codeSnippet;
        
        kafkaTemplate.send("review-requests", reviewId, payload);
        
        return reviewId;
    }
}
