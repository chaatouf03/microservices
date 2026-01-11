package com.org.notification.service;

import com.org.notification.event.EmpruntEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @KafkaListener(topics = "emprunt-created", groupId = "notification-group")
    public void consumeEmpruntCreatedEvent(EmpruntEvent event) {
        logger.info("=== NOTIFICATION ===");
        logger.info("Event reçu: {}", event);
        logger.info("Emprunt créé - ID: {}, User ID: {}, Book ID: {}, Type: {}, Timestamp: {}", 
                    event.getEmpruntId(), 
                    event.getUserId(), 
                    event.getBookId(), 
                    event.getEventType(), 
                    event.getTimestamp());
        logger.info("Notification envoyée avec succès pour l'emprunt ID: {}", event.getEmpruntId());
        logger.info("===================");
        
        // Simuler l'envoi de notification (log ou console)
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("NOTIFICATION D'EMPRUNT CRÉÉ");
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("Emprunt ID: " + event.getEmpruntId());
        System.out.println("User ID: " + event.getUserId());
        System.out.println("Book ID: " + event.getBookId());
        System.out.println("Type d'événement: " + event.getEventType());
        System.out.println("Date: " + event.getTimestamp());
        System.out.println("═══════════════════════════════════════════════════════");
    }
}
