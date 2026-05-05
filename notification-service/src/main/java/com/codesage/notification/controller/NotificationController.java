package com.codesage.notification.controller;

import com.codesage.notification.service.NotificationStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationStore notificationStore;

    @GetMapping("/{reviewId}")
    public ResponseEntity<?> getReviewResult(@PathVariable String reviewId) {
        String result = notificationStore.getResult(reviewId);
        
        if (result == null) {
            return ResponseEntity.ok(Map.of("status", "PENDING"));
        }
        
        return ResponseEntity.ok(Map.of(
            "status", "COMPLETED",
            "result", result
        ));
    }
}
