package com.example.springbootkafkaexample.audit.service;

import com.example.springbootkafkaexample.audit.mapper.AuditMapper;
import com.example.springbootkafkaexample.audit.model.WishlistAudit;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {
    private final AuditMapper auditMapper;

    public KafkaConsumerService(AuditMapper auditMapper) {
        this.auditMapper = auditMapper;
    }

    @KafkaListener(topics = "${spring.kafka.template.default-topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(WishlistAudit wishlistAudit) {
        auditMapper.saveAudit(wishlistAudit);
    }
}
