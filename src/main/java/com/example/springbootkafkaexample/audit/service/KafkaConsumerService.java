package com.example.springbootkafkaexample.audit.service;

import com.example.springbootkafkaexample.audit.mapper.AuditMapper;
import com.example.springbootkafkaexample.audit.model.WishlistAudit;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {
    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerService.class);

    private final AuditMapper auditMapper;

    public KafkaConsumerService(AuditMapper auditMapper) {
        this.auditMapper = auditMapper;
    }

    @KafkaListener(topics = "${spring.kafka.template.default-topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(ConsumerRecord<String, WishlistAudit> record) {
        WishlistAudit wishlistAudit = record.value();
        auditMapper.saveAudit(wishlistAudit);
        logger.info(
                "Consumed Kafka audit message: operation={}, wishlistId={}, topic={}, partition={}, offset={}",
                wishlistAudit.getOperation(),
                wishlistAudit.getWishlistId(),
                record.topic(),
                record.partition(),
                record.offset()
        );
    }
}
