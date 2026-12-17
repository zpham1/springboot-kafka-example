package com.example.springbootkafkaexample.audit.service;

import com.example.springbootkafkaexample.audit.mapper.AuditMapper;
import com.example.springbootkafkaexample.audit.model.AuditOperationType;
import com.example.springbootkafkaexample.audit.model.WishlistAudit;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import com.example.springbootkafkaexample.entity.WishlistItemEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

@Service
public class AuditService {
    private static final Logger logger = LoggerFactory.getLogger(AuditService.class);

    private final AuditMapper auditMapper;
    private final KafkaProducerService kafkaProducerService;
    private final Executor auditExecutor;

    public AuditService(
            AuditMapper auditMapper,
            KafkaProducerService kafkaProducerService,
            @Qualifier("auditExecutor") Executor auditExecutor
    ) {
        this.auditMapper = auditMapper;
        this.kafkaProducerService = kafkaProducerService;
        this.auditExecutor = auditExecutor;
    }

    public CompletableFuture<Void> processAudit(
            AuditOperationType operation,
            WishlistEntity wishlist,
            WishlistItemEntity affectedItem,
            WishlistEntity previousWishlist,
            WishlistItemEntity previousItem
    ) {
        WishlistAudit audit = auditMapper.mapWishlistAudit(
                wishlist, operation, affectedItem, previousWishlist, previousItem
        );
        CompletableFuture<Void> completion = new CompletableFuture<>();
        Runnable sendAudit = () -> {
            try {
                auditExecutor.execute(() -> kafkaProducerService.send(audit)
                        .whenComplete((ignored, failure) -> {
                            if (failure != null) {
                                logger.error("Failed to publish {} audit for wishlist {}",
                                        operation, wishlist.getWishlistId(), failure);
                                completion.completeExceptionally(failure);
                            } else {
                                completion.complete(null);
                            }
                        }));
            } catch (RejectedExecutionException exception) {
                logger.error("Audit executor rejected {} audit for wishlist {}",
                        operation, wishlist.getWishlistId(), exception);
                completion.completeExceptionally(exception);
            }
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendAudit.run();
                }

                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) {
                        completion.completeExceptionally(
                                new IllegalStateException("Wishlist transaction rolled back; audit was not published")
                        );
                    }
                }
            });
        } else {
            sendAudit.run();
        }
        return completion;
    }
}
