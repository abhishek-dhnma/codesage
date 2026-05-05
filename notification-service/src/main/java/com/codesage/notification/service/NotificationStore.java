package com.codesage.notification.service;

import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationStore {
    private final ConcurrentHashMap<String, String> reviewResults = new ConcurrentHashMap<>();

    public void saveResult(String reviewId, String result) {
        reviewResults.put(reviewId, result);
    }

    public String getResult(String reviewId) {
        return reviewResults.get(reviewId);
    }
}
