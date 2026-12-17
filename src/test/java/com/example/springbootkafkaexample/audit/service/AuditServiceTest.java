package com.example.springbootkafkaexample.audit.service;

import com.example.springbootkafkaexample.audit.model.AuditOperationType;
import com.example.springbootkafkaexample.audit.model.WishlistAudit;
import com.example.springbootkafkaexample.audit.mapper.AuditMapper;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuditServiceTest {

    @Test
    void mapsWishlistAndDispatchesAuditAsynchronously() {
        KafkaProducerService producer = mock(KafkaProducerService.class);
        AuditMapper mapper = mock(AuditMapper.class);
        WishlistAudit mappedAudit = new WishlistAudit();
        mappedAudit.setWishlistId("wishlist-1");
        mappedAudit.setCustomerId("customer-1");
        mappedAudit.setOperation("CREATE_WISHLIST");
        when(mapper.mapWishlistAudit(any(), any(), any(), any(), any())).thenReturn(mappedAudit);
        when(producer.send(any(WishlistAudit.class))).thenReturn(CompletableFuture.completedFuture(null));
        AuditService service = new AuditService(mapper, producer, Runnable::run);
        WishlistEntity wishlist = WishlistEntity.builder()
                .wishlistId("wishlist-1")
                .customerId("customer-1")
                .wishlistName("Favorites")
                .createChannel("web")
                .createdTimestamp(Timestamp.from(Instant.parse("2026-12-16T12:00:00Z")))
                .build();

        service.processAudit(AuditOperationType.CREATE_WISHLIST, wishlist, null, null, null).join();

        var auditCaptor = org.mockito.ArgumentCaptor.forClass(WishlistAudit.class);
        verify(producer).send(auditCaptor.capture());
        WishlistAudit audit = auditCaptor.getValue();
        assertThat(audit.getWishlistId()).isEqualTo("wishlist-1");
        assertThat(audit.getCustomerId()).isEqualTo("customer-1");
        assertThat(audit.getOperation()).isEqualTo("CREATE_WISHLIST");
        verify(mapper).mapWishlistAudit(
                org.mockito.ArgumentMatchers.same(wishlist),
                org.mockito.ArgumentMatchers.eq(AuditOperationType.CREATE_WISHLIST),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull()
        );
    }
}
