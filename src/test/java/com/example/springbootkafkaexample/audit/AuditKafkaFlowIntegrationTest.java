package com.example.springbootkafkaexample.audit;

import com.example.springbootkafkaexample.contract.WishlistItemRequest;
import com.example.springbootkafkaexample.contract.WishlistRequest;
import com.example.springbootkafkaexample.entity.WishlistItemAuditTrailEntity;
import com.example.springbootkafkaexample.repository.WishlistAuditTrailRepository;
import com.example.springbootkafkaexample.service.WishlistItemService;
import com.example.springbootkafkaexample.service.WishlistService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.kafka.listener.auto-startup=true",
        "spring.kafka.consumer.auto-offset-reset=earliest"
})
@ActiveProfiles("test")
@EmbeddedKafka(partitions = 1, topics = "wishlist-topic")
@DirtiesContext
class AuditKafkaFlowIntegrationTest {

    @Autowired
    private WishlistService wishlistService;

    @Autowired
    private WishlistItemService wishlistItemService;

    @Autowired
    private WishlistAuditTrailRepository auditTrailRepository;

    @Test
    void wishlistAndItemOperationsFlowThroughKafkaIntoAuditTable() {
        String customerId = "customer-" + UUID.randomUUID();
        var wishlist = wishlistService.create(new WishlistRequest(
                customerId, "Favorites", "Description", "Agent", "Remarks",
                "ACTIVE"
        ), "web");
        String wishlistId = wishlist.wishlistId();

        wishlistService.update(wishlistId, new WishlistRequest(
                customerId, "Updated favorites", "Updated description", "Agent", "Remarks",
                "ACTIVE"
        ), "agent-portal");
        var item = wishlistItemService.create(wishlistId,
                new WishlistItemRequest("source-1", "retail", "SKU-1", "Added"), "mobile");
        wishlistItemService.update(item.itemId(),
                new WishlistItemRequest("source-2", "travel", "SKU-2", "Updated"), "agent-portal");
        wishlistItemService.delete(item.itemId(), "delete-channel");
        wishlistService.delete(wishlistId, "delete-channel");

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {
            var audits = auditTrailRepository.findAll().stream()
                    .filter(audit -> wishlistId.equals(audit.getWishlistId()))
                    .toList();
            assertThat(audits).hasSize(6);
            assertThat(audits)
                    .extracting(WishlistItemAuditTrailEntity::getOperationType)
                    .containsExactlyInAnyOrder(
                            "CREATE_WISHLIST",
                            "UPDATE_WISHLIST",
                            "ADD_ITEM",
                            "UPDATE_ITEM",
                            "DELETE_ITEM",
                            "DELETE_WISHLIST"
                    );
            assertThat(audits).allSatisfy(audit -> {
                assertThat(audit.getWishlistItemAuditId()).isNotNull();
                assertThat(audit.getCustomerId()).isEqualTo(customerId);
                assertThat(audit.getCurrentWishlistListTx()).contains("\"wishlistId\":\"" + wishlistId + "\"");
            });
            assertThat(find(audits, "CREATE_WISHLIST").getChannelId()).isEqualTo("web");
            assertThat(find(audits, "CREATE_WISHLIST").getCreatedTimestamp())
                    .isEqualTo(find(audits, "CREATE_WISHLIST").getLastUpdatedTimestamp());
            assertThat(find(audits, "UPDATE_WISHLIST").getChannelId()).isEqualTo("agent-portal");
            assertThat(find(audits, "ADD_ITEM").getChannelId()).isEqualTo("mobile");
            assertThat(find(audits, "ADD_ITEM").getCreatedTimestamp())
                    .isEqualTo(find(audits, "ADD_ITEM").getLastUpdatedTimestamp());
            assertThat(find(audits, "UPDATE_ITEM").getChannelId()).isEqualTo("agent-portal");
            assertThat(find(audits, "DELETE_ITEM").getChannelId()).isEqualTo("delete-channel");
            assertThat(find(audits, "DELETE_ITEM").getLastUpdatedTimestamp())
                    .isAfter(find(audits, "UPDATE_ITEM").getLastUpdatedTimestamp());
            assertThat(find(audits, "DELETE_WISHLIST").getChannelId()).isEqualTo("delete-channel");
            assertThat(find(audits, "DELETE_WISHLIST").getLastUpdatedTimestamp())
                    .isAfter(find(audits, "UPDATE_WISHLIST").getLastUpdatedTimestamp());
            assertThat(find(audits, "UPDATE_WISHLIST").getPreviousWishlistListTx())
                    .contains("\"wishlistName\":\"Favorites\"");
            assertThat(find(audits, "UPDATE_WISHLIST").getCurrentWishlistListTx())
                    .contains("\"wishlistName\":\"Updated favorites\"");
            assertThat(find(audits, "UPDATE_ITEM").getPreviousWishlistListTx())
                    .contains("\"itemSourceId\":\"source-1\"");
            assertThat(find(audits, "UPDATE_ITEM").getChangeValTx())
                    .contains("\"fieldName\":\"itemSourceId\"")
                    .contains("\"changedFrom\":\"source-1\"")
                    .contains("\"changedTo\":\"source-2\"");
            assertThat(find(audits, "DELETE_ITEM").getCurrentWishlistListTx())
                    .contains("\"itemId\":\"" + item.itemId() + "\"")
                    .contains("\"updatedChannel\":\"delete-channel\"");
            assertThat(find(audits, "DELETE_WISHLIST").getCurrentWishlistListTx())
                    .contains("\"updatedChannel\":\"delete-channel\"");
        });
    }

    private static WishlistItemAuditTrailEntity find(
            java.util.List<WishlistItemAuditTrailEntity> audits,
            String operation
    ) {
        return audits.stream()
                .filter(audit -> operation.equals(audit.getOperationType()))
                .findFirst()
                .orElseThrow();
    }
}
