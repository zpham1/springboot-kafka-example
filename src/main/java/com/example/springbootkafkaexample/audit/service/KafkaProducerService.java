package com.example.springbootkafkaexample.audit.service;

import com.example.springbootkafkaexample.audit.model.WishlistAudit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class KafkaProducerService {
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
        return send.thenApply(result -> null);
    }
}
