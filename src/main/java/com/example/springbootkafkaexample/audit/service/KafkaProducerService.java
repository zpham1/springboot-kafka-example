package com.example.springbootkafkaexample.audit.service;

import com.example.springbootkafkaexample.audit.model.WishlistAudit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class KafkaProducerService {
    private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);

    private final KafkaTemplate<String, WishlistAudit> kafkaTemplate;
    private final String topic;

    public KafkaProducerService(
            KafkaTemplate<String, WishlistAudit> kafkaTemplate,
            @Value("${spring.kafka.template.default-topic}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public CompletableFuture<Void> send(WishlistAudit wishlistAudit) {
        CompletableFuture<SendResult<String, WishlistAudit>> send =
                kafkaTemplate.send(topic, wishlistAudit.getWishlistId(), wishlistAudit);
        return send.thenAccept(result -> logger.info(
                "Sent Kafka audit message: operation={}, wishlistId={}, topic={}, partition={}, offset={}",
                wishlistAudit.getOperation(),
                wishlistAudit.getWishlistId(),
                result.getRecordMetadata().topic(),
                result.getRecordMetadata().partition(),
                result.getRecordMetadata().offset()
        )).whenComplete((ignored, failure) -> {
            if (failure != null) {
                logger.error(
                        "Failed to send Kafka audit message: operation={}, wishlistId={}, topic={}",
                        wishlistAudit.getOperation(),
                        wishlistAudit.getWishlistId(),
                        topic,
                        failure
                );
            }
        });
    }
}
