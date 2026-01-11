package com.org.emprunt.service;

import com.org.emprunt.event.EmpruntEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EmpruntEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(EmpruntEventProducer.class);
    private static final String TOPIC = "emprunt-created";

    private final KafkaTemplate<String, EmpruntEvent> kafkaTemplate;

    public EmpruntEventProducer(KafkaTemplate<String, EmpruntEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendEmpruntCreatedEvent(EmpruntEvent event) {
        try {
            kafkaTemplate.send(TOPIC, event);
            logger.info("Event sent successfully to topic {}: {}", TOPIC, event);
        } catch (Exception e) {
            logger.error("Error sending event to Kafka: {}", e.getMessage(), e);
        }
    }
}
