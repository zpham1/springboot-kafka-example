package com.example.springbootkafkaexample;

import com.example.springbootkafkaexample.entity.WishlistEntity;
import com.example.springbootkafkaexample.entity.WishlistItemAuditTrailEntity;
import com.example.springbootkafkaexample.entity.WishlistItemEntity;
import com.example.springbootkafkaexample.repository.WishlistAuditTrailRepository;
import com.example.springbootkafkaexample.repository.WishlistItemRepository;
import com.example.springbootkafkaexample.repository.WishlistRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RepositoryIntegrationTests {

    @Autowired
    private WishlistRepository wishlistRepository;

    @Autowired
    private WishlistItemRepository wishlistItemRepository;

    @Autowired
    private WishlistAuditTrailRepository wishlistAuditTrailRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void wishlistRepositoryQueriesByCustomerAndUpdatesTimestamp() {
        String customerId = "customer-" + UUID.randomUUID();
        WishlistEntity wishlist = saveWishlist(customerId);
        WishlistItemEntity item = saveItem(wishlist, "source-1", "retail", "SKU-1");
        entityManager.flush();
        entityManager.clear();

        assertThat(wishlistRepository.findAllWishlistByCustomerId(customerId))
                .singleElement()
                .satisfies(found -> {
                    assertThat(found.getWishlistId()).isEqualTo(wishlist.getWishlistId());
                    assertThat(found.getItems()).extracting(WishlistItemEntity::getItemId)
                            .containsExactly(item.getItemId());
                });
        assertThat(wishlistRepository.getWishlistCountByCustomerId(customerId)).isEqualTo(1L);
        assertThat(wishlistRepository.findWishlistEnitityByCustomerIDAndWishlistId(
                customerId, wishlist.getWishlistId()
        )).isNotNull();
        assertThat(wishlistRepository.findWishlistEnitityByCustomerIDAndWishlistId(
                "another-customer", wishlist.getWishlistId()
        )).isNull();
        assertThat(wishlistRepository.findByWishlistId(wishlist.getWishlistId()).getItems())
                .extracting(WishlistItemEntity::getItemId)
                .containsExactly(item.getItemId());

        Timestamp updateTime = Timestamp.from(Instant.now());
        wishlistRepository.updateWishlistLastUpdateTimestamp(wishlist.getWishlistId(), updateTime);
        wishlistRepository.flush();
        entityManager.clear();

        assertThat(wishlistRepository.findById(wishlist.getWishlistId()).orElseThrow()
                .getLastUpdatedTimestamp().getTime()).isEqualTo(updateTime.getTime());
    }

    @Test
    void wishlistItemRepositoryFindsDuplicatesAndCountsItems() {
        String customerId = "customer-" + UUID.randomUUID();
        WishlistEntity wishlist = saveWishlist(customerId);
        WishlistItemEntity matchingItem = saveItem(wishlist, "source-1", "retail", "SKU-1");
        saveItem(wishlist, "source-2", "travel", "SKU-2");
        entityManager.flush();
        entityManager.clear();

        assertThat(wishlistItemRepository.findDuplicateItems(customerId, "source-1", "retail", "SKU-1"))
                .extracting(WishlistItemEntity::getItemId)
                .containsExactly(matchingItem.getItemId());
        assertThat(wishlistItemRepository.findDuplicateItemsForCustomer(
                customerId, "source-1", "retail", "SKU-1"
        )).isTrue();
        assertThat(wishlistItemRepository.findDuplicateItemsForCustomer(
                customerId, "not-present", "retail", "SKU-1"
        )).isFalse();
        assertThat(wishlistItemRepository.findByWishlistId(wishlist.getWishlistId())).isEqualTo(2L);
    }

    @Test
    void deletingWishlistAlsoDeletesItsItems() {
        WishlistEntity wishlist = saveWishlist("customer-" + UUID.randomUUID());
        WishlistItemEntity item = saveItem(wishlist, "source-1", "retail", "SKU-1");
        entityManager.flush();
        entityManager.clear();

        WishlistEntity loadedWishlist = wishlistRepository.findByWishlistId(wishlist.getWishlistId());
        wishlistRepository.delete(loadedWishlist);
        wishlistRepository.flush();

        assertThat(wishlistItemRepository.findById(item.getItemId())).isEmpty();
    }

    @Test
    void auditTrailRepositoryFindsMaximumIdAndWishlistRecord() {
        Integer previousMax = wishlistAuditTrailRepository.getMaxWishlistAuditId();
        String wishlistId = UUID.randomUUID().toString();
        WishlistItemAuditTrailEntity savedAudit = wishlistAuditTrailRepository.saveAndFlush(WishlistItemAuditTrailEntity.builder()
                .channelId("web")
                .customerId("customer-1")
                .wishlistId(wishlistId)
                .operationType("CREATE")
                .createdTimestamp(Timestamp.from(Instant.now()))
                .build());

        assertThat(savedAudit.getWishlistItemAuditId()).isNotNull();
        assertThat(wishlistAuditTrailRepository.getMaxWishlistAuditId())
                .isGreaterThan(previousMax == null ? 0 : previousMax);
        assertThat(wishlistAuditTrailRepository.findWishlistAuditTrailEntityByWishlistId(wishlistId))
                .satisfies(audit -> {
                    assertThat(audit.getWishlistItemAuditId()).isEqualTo(savedAudit.getWishlistItemAuditId());
                    assertThat(audit.getOperationType()).isEqualTo("CREATE");
                });
    }

    private WishlistEntity saveWishlist(String customerId) {
        return wishlistRepository.saveAndFlush(WishlistEntity.builder()
                .wishlistId(UUID.randomUUID().toString())
                .customerId(customerId)
                .wishlistName("Test wishlist")
                .createChannel("integration-test")
                .createdTimestamp(Timestamp.from(Instant.now()))
                .build());
    }

    private WishlistItemEntity saveItem(
            WishlistEntity wishlist,
            String itemSourceId,
            String itemLob,
            String itemSourceCode
    ) {
        return wishlistItemRepository.saveAndFlush(WishlistItemEntity.builder()
                .itemId(UUID.randomUUID().toString())
                .wishlist(wishlist)
                .itemSourceId(itemSourceId)
                .itemLOB(itemLob)
                .itemSourceCode(itemSourceCode)
                .createChannel("integration-test")
                .createdTimestamp(Timestamp.from(Instant.now()))
                .build());
    }
}
