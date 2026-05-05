package com.codesage.notification;

import com.codesage.notification.service.NotificationStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.KafkaListener;

@SpringBootApplication
public class NotificationApplication {

    @Autowired
    private NotificationStore notificationStore;

    public static void main(String[] args) {
        SpringApplication.run(NotificationApplication.class, args);
    }

    @KafkaListener(topics = "review-results", groupId = "notification-group")
    public void consumeReviewResult(String message) {
        System.out.println("Notification Service - Received message.");
        String[] parts = message.split(":::", 2);
        if (parts.length == 2) {
            notificationStore.saveResult(parts[0], parts[1]);
            System.out.println("Saved result for review ID: " + parts[0]);
        }
    }
}
