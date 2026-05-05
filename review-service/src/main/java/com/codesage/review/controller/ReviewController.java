package com.codesage.review.controller;

import com.codesage.review.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/review")
@CrossOrigin(origins = "*")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping("/submit")
    public ResponseEntity<?> submitCodeForReview(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        if (code == null || code.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Code snippet cannot be empty"));
        }
        
        String reviewId = reviewService.requestReview(code);
        return ResponseEntity.accepted().body(Map.of(
            "message", "Review requested successfully.",
            "reviewId", reviewId,
            "status", "PENDING"
        ));
    }
}
