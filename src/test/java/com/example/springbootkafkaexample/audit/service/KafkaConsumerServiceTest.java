package com.example.springbootkafkaexample.audit.service;

import com.example.springbootkafkaexample.audit.model.WishlistAudit;
import com.example.springbootkafkaexample.audit.model.WishlistItemAudit;
import com.example.springbootkafkaexample.entity.WishlistItemAuditTrailEntity;
import com.example.springbootkafkaexample.repository.WishlistAuditTrailRepository;
import com.example.springbootkafkaexample.audit.mapper.AuditMapper;
import org.junit.jupiter.api.Test;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.json.JsonMapper;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class KafkaConsumerServiceTest {

    @Test
    void mapsAndPersistsCompleteWishlistAuditMessage() {
        WishlistAuditTrailRepository repository = mock(WishlistAuditTrailRepository.class);
        AuditMapper mapper = new AuditMapper(repository, JsonMapper.builder().build());
        KafkaConsumerService consumer = new KafkaConsumerService(mapper);
        WishlistAudit audit = new WishlistAudit();
        audit.setWishlistId("wishlist-1");
        audit.setCustomerId("customer-1");
        audit.setWishlistName("Favorites");
        audit.setOperation("UPDATE_ITEM");
        audit.setOperationChannel("mobile");
        audit.setCreateTimestamp("2026-12-16T12:00:00Z");
        audit.setLastUpdatedTimestamp("2026-12-16T12:30:00Z");

        WishlistItemAudit item = new WishlistItemAudit();
        item.setItemId("item-1");
        item.setItemSourceId("source-1");
        item.setItemLOB("retail");
        item.setItemSource("SKU-1");
        item.setItemNotes("Changed note");
        audit.setWishlistItems(Set.of(item));
        audit.setCurrentWishlistListTx("""
                {"wishlistId":"wishlist-1","wishlistItems":[{"itemId":"item-1","itemSource":"SKU-1"}]}
                """);
        audit.setChangeTx("""
                {"operationType":"UPDATE_ITEM","updateItemOperation":{"itemId":"item-1"}}
                """);

        consumer.consume(new ConsumerRecord<>("wishlist-topic", 0, 1L, "wishlist-1", audit));

        ArgumentCaptor<WishlistItemAuditTrailEntity> captor =
                ArgumentCaptor.forClass(WishlistItemAuditTrailEntity.class);
        verify(repository).save(captor.capture());
        WishlistItemAuditTrailEntity saved = captor.getValue();
        assertThat(saved.getWishlistId()).isEqualTo("wishlist-1");
        assertThat(saved.getCustomerId()).isEqualTo("customer-1");
        assertThat(saved.getOperationType()).isEqualTo("UPDATE_ITEM");
        assertThat(saved.getChannelId()).isEqualTo("mobile");
        assertThat(saved.getCreatedTimestamp()).isNotNull();
        assertThat(saved.getLastUpdatedTimestamp()).isNotNull();
        assertThat(saved.getCurrentWishlistListTx())
                .contains("\"wishlistId\":\"wishlist-1\"")
                .contains("\"itemId\":\"item-1\"")
                .contains("\"itemSource\":\"SKU-1\"");
        assertThat(saved.getChangeValTx()).contains("\"operationType\":\"UPDATE_ITEM\"")
                .contains("\"updateItemOperation\"");
    }
}
