package com.example.springbootkafkaexample.audit.mapper;

import com.example.springbootkafkaexample.audit.model.WishlistAudit;
import com.example.springbootkafkaexample.audit.model.WishlistItemAudit;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import com.example.springbootkafkaexample.entity.WishlistItemAuditTrailEntity;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class AuditMapperTest {

    @Test
    void usesRecordTimestampForCreatedAuditRows() {
        String recordTimestamp = "2026-12-16T12:00:00Z";
        String auditTimestamp = "2026-12-16T12:00:01Z";

        for (String operation : Set.of("CREATE_WISHLIST", "ADD_ITEM")) {
            WishlistAudit audit = new WishlistAudit();
            audit.setOperation(operation);
            audit.setOperationChannel("web");
            audit.setAuditTimestamp(auditTimestamp);
            audit.setLastUpdatedTimestamp(recordTimestamp);

            WishlistItemAuditTrailEntity trail = AuditMapper.toAuditTrailEntity(audit);

            assertThat(trail.getCreatedTimestamp()).isEqualTo(Timestamp.from(Instant.parse(recordTimestamp)));
            assertThat(trail.getLastUpdatedTimestamp()).isEqualTo(Timestamp.from(Instant.parse(recordTimestamp)));
        }
    }

    @Test
    void usesDeleteOperationTimestampAndChannelForAuditRows() {
        WishlistAudit audit = new WishlistAudit();
        audit.setOperation("DELETE_ITEM");
        audit.setOperationChannel("delete-channel");
        audit.setAuditTimestamp("2026-12-16T12:30:01Z");
        audit.setLastUpdatedTimestamp("2026-12-16T12:30:00Z");

        WishlistItemAuditTrailEntity trail = AuditMapper.toAuditTrailEntity(audit);

        assertThat(trail.getChannelId()).isEqualTo("delete-channel");
        assertThat(trail.getLastUpdatedTimestamp())
                .isEqualTo(Timestamp.from(Instant.parse("2026-12-16T12:30:00Z")));
    }

    @Test
    void mapsWishlistAuditToEntitiesAndBack() {
        WishlistAudit audit = new WishlistAudit();
        audit.setWishlistId("wishlist-1");
        audit.setCustomerId("customer-1");
        audit.setWishlistName("Favorites");
        audit.setWishlistDescription("Saved items");
        audit.setAgentRemarks("Reviewed");
        audit.setOperation("UPDATE");
        audit.setCreatedChannel("web");
        audit.setUpdatedChannel("agent");
        audit.setCreateTimestamp("2026-12-16T12:00:00Z");
        audit.setLastUpdatedTimestamp("2026-12-16T12:30:00Z");

        WishlistItemAudit item = new WishlistItemAudit();
        item.setItemId("item-1");
        item.setItemSourceId("source-1");
        item.setItemLOB("retail");
        item.setItemSource("web");
        item.setItemNotes("note");
        item.setCreatedChannel("web");
        item.setCreateTimestamp("2026-12-16T12:00:00Z");
        audit.setWishlistItems(Set.of(item));

        WishlistEntity wishlist = AuditMapper.toWishlistEntity(audit);
        assertThat(wishlist.getWishlistId()).isEqualTo("wishlist-1");
        assertThat(wishlist.getCustomerId()).isEqualTo("customer-1");
        assertThat(wishlist.getCreatedTimestamp()).isEqualTo(Timestamp.from(Instant.parse("2026-12-16T12:00:00Z")));
        assertThat(wishlist.getItems()).singleElement().satisfies(mappedItem -> {
            assertThat(mappedItem.getItemId()).isEqualTo("item-1");
            assertThat(mappedItem.getWishlist()).isSameAs(wishlist);
            assertThat(mappedItem.getItemSourceCode()).isEqualTo("web");
        });

        WishlistItemAuditTrailEntity trail = AuditMapper.toAuditTrailEntity(audit);
        assertThat(trail.getChannelId()).isEqualTo("agent");
        assertThat(trail.getOperationType()).isEqualTo("UPDATE");
        assertThat(trail.getWishlistId()).isEqualTo("wishlist-1");

        WishlistAudit mappedAudit = AuditMapper.toWishlistAudit(trail);
        assertThat(mappedAudit.getWishlistId()).isEqualTo("wishlist-1");
        assertThat(mappedAudit.getCustomerId()).isEqualTo("customer-1");
        assertThat(mappedAudit.getUpdatedChannel()).isEqualTo("agent");
        assertThat(mappedAudit.getCreateTimestamp()).isEqualTo("2026-12-16T12:00:00Z");
    }

    @Test
    void mapsWishlistIdToAuditTrailEntity() {
        WishlistItemAuditTrailEntity trail = AuditMapper.toAuditTrailEntity("wishlist-1");

        assertThat(trail.getWishlistId()).isEqualTo("wishlist-1");
    }

    @Test
    void createsWishlistUpdateHistoryForChangedFields() {
        WishlistAudit audit = new WishlistAudit();
        audit.setOperation("UPDATE");
        audit.setWishlistName("New name");
        audit.setWishlistDescription("Same description");
        audit.setAgentRemarks("New remarks");

        WishlistEntity previous = WishlistEntity.builder()
                .wishlistName("Old name")
                .wishlistDescription("Same description")
                .agentRemarks("Old remarks")
                .build();

        var operations = AuditMapper.updateWishlistAuditHistory(audit, previous);

        assertThat(operations.getOperationType()).isEqualTo("UPDATE");
        assertThat(operations.getUpdateOperationDetails())
                .extracting("fieldName", "changedFrom", "changedTo")
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("wishlistName", "Old name", "New name"),
                        org.assertj.core.groups.Tuple.tuple("agentRemarks", "Old remarks", "New remarks")
                );
    }
}
