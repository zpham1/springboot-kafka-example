package com.example.springbootkafkaexample.service;

import com.example.springbootkafkaexample.audit.service.AuditService;
import com.example.springbootkafkaexample.audit.model.AuditOperationType;
import com.example.springbootkafkaexample.contract.WishlistItemRequest;
import com.example.springbootkafkaexample.contract.WishlistItemResponse;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import com.example.springbootkafkaexample.entity.WishlistItemEntity;
import com.example.springbootkafkaexample.repository.WishlistItemRepository;
import com.example.springbootkafkaexample.repository.WishlistRepository;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WishlistItemServiceImplTest {

    @Mock
    private WishlistRepository wishlistRepository;

    @Mock
    private WishlistItemRepository wishlistItemRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private WishlistItemServiceImpl wishlistItemService;

    @Test
    void createsItemInWishlistWithGeneratedIdAndTimestamps() {
        WishlistEntity wishlist = wishlist("wishlist-1");
        when(wishlistRepository.findByWishlistId("wishlist-1")).thenReturn(wishlist);
        when(wishlistItemRepository.save(any(WishlistItemEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WishlistItemResponse response = wishlistItemService.create("wishlist-1", itemRequest(), "web");

        assertThat(UUID.fromString(response.itemId())).isNotNull();
        assertThat(response.wishlistId()).isEqualTo("wishlist-1");
        assertThat(response.itemSourceId()).isEqualTo("product-1");
        assertThat(response.itemLOB()).isEqualTo("retail");
        assertThat(response.itemSourceCode()).isEqualTo("SKU-1");
        assertThat(response.itemNotes()).isEqualTo("Note");
        assertThat(response.createChannel()).isEqualTo("web");
        assertThat(response.updatedChannel()).isEqualTo(response.createChannel());
        assertThat(response.createdTimestamp()).isNotNull();
        assertThat(response.lastUpdatedTimestamp()).isEqualTo(response.createdTimestamp());
        assertThat(wishlist.getItems()).hasSize(1);
        verify(auditService).processAudit(
                eq(AuditOperationType.ADD_ITEM),
                any(WishlistEntity.class),
                any(WishlistItemEntity.class),
                isNull(),
                isNull()
        );
    }

    @Test
    void rejectsMissingWishlistOrClientId() {
        when(wishlistRepository.findByWishlistId("missing")).thenReturn(null);
        assertNotFound(() -> wishlistItemService.create("missing", itemRequest(), "web"));

        when(wishlistRepository.findByWishlistId("wishlist-1")).thenReturn(wishlist("wishlist-1"));
        assertBadRequest(() -> wishlistItemService.create("wishlist-1", itemRequest(), " "));
    }

    @Test
    void listsItemsForWishlistAndRejectsMissingWishlist() {
        WishlistEntity wishlist = wishlist("wishlist-1");
        wishlist.setItems(Set.of(item("item-1", wishlist)));
        when(wishlistRepository.findByWishlistId("wishlist-1")).thenReturn(wishlist);
        when(wishlistRepository.findByWishlistId("missing")).thenReturn(null);

        assertThat(wishlistItemService.getAll("wishlist-1"))
                .singleElement()
                .satisfies(response -> assertThat(response.itemId()).isEqualTo("item-1"));

        WishlistEntity emptyWishlist = wishlist("wishlist-empty");
        when(wishlistRepository.findByWishlistId("wishlist-empty")).thenReturn(emptyWishlist);
        assertThat(wishlistItemService.getAll("wishlist-empty")).isEmpty();

        assertNotFound(() -> wishlistItemService.getAll("missing"));
    }

    @Test
    void getsItemByUniqueIdAndReturnsNotFoundWhenMissing() {
        when(wishlistItemRepository.findById("item-1"))
                .thenReturn(Optional.of(item("item-1", wishlist("wishlist-1"))));
        when(wishlistItemRepository.findById("missing")).thenReturn(Optional.empty());

        assertThat(wishlistItemService.getById("item-1").wishlistId()).isEqualTo("wishlist-1");
        assertNotFound(() -> wishlistItemService.getById("missing"));
    }

    @Test
    void updatesItemFieldsAndRefreshesUpdateTimestamp() {
        WishlistItemEntity item = item("item-1", wishlist("wishlist-1"));
        when(wishlistItemRepository.findById("item-1")).thenReturn(Optional.of(item));
        when(wishlistItemRepository.save(any(WishlistItemEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        WishlistItemRequest request = new WishlistItemRequest(
                "product-2", "travel", "SKU-2", "Updated note"
        );

        WishlistItemResponse response = wishlistItemService.update("item-1", request, "postman");

        assertThat(response.itemSourceId()).isEqualTo("product-2");
        assertThat(response.itemLOB()).isEqualTo("travel");
        assertThat(response.itemSourceCode()).isEqualTo("SKU-2");
        assertThat(response.itemNotes()).isEqualTo("Updated note");
        assertThat(response.updatedChannel()).isEqualTo("postman");
        assertThat(response.updatedChannel()).isNotEqualTo(item.getCreateChannel());
        assertThat(response.lastUpdatedTimestamp()).isNotNull();
        assertThat(response.lastUpdatedTimestamp()).isNotEqualTo(item.getCreatedTimestamp().toInstant());
        verify(auditService).processAudit(
                eq(AuditOperationType.UPDATE_ITEM),
                any(WishlistEntity.class),
                any(WishlistItemEntity.class),
                any(WishlistEntity.class),
                any(WishlistItemEntity.class)
        );
    }

    @Test
    void updateReturnsNotFoundWhenItemIsMissing() {
        when(wishlistItemRepository.findById("missing")).thenReturn(Optional.empty());

        assertNotFound(() -> wishlistItemService.update("missing", itemRequest(), "postman"));
    }

    @Test
    void updateRequiresClientId() {
        assertBadRequest(() -> wishlistItemService.update("item-1", itemRequest(), " "));
    }

    @Test
    void deletesItemAndRejectsMissingItem() {
        assertBadRequest(() -> wishlistItemService.delete("item-1", " "));
        WishlistItemEntity item = item("item-1", wishlist("wishlist-1"));
        when(wishlistItemRepository.findById("item-1")).thenReturn(Optional.of(item));
        when(wishlistItemRepository.findById("missing")).thenReturn(Optional.empty());

        wishlistItemService.delete("item-1", "delete-channel");

        verify(wishlistItemRepository).delete(any(WishlistItemEntity.class));
        verify(auditService).processAudit(
                eq(AuditOperationType.DELETE_ITEM),
                any(WishlistEntity.class),
                any(WishlistItemEntity.class),
                isNull(),
                isNull()
        );
        assertThat(item.getUpdatedChannel()).isEqualTo("delete-channel");
        assertThat(item.getLastUpdatedTimestamp()).isNotNull();
        assertNotFound(() -> wishlistItemService.delete("missing", "delete-channel"));
    }

    private static WishlistEntity wishlist(String id) {
        return WishlistEntity.builder()
                .wishlistId(id)
                .customerId("customer-1")
                .wishlistName("Favorites")
                .createChannel("test")
                .createdTimestamp(Timestamp.from(Instant.now()))
                .build();
    }

    private static WishlistItemEntity item(String id, WishlistEntity wishlist) {
        return WishlistItemEntity.builder()
                .itemId(id)
                .wishlist(wishlist)
                .itemSourceId("product-1")
                .itemLOB("retail")
                .itemSourceCode("SKU-1")
                .itemNotes("Note")
                .createChannel("test")
                .createdTimestamp(Timestamp.from(Instant.now()))
                .build();
    }

    private static WishlistItemRequest itemRequest() {
        return new WishlistItemRequest(
                "product-1", "retail", "SKU-1", "Note"
        );
    }

    private static void assertBadRequest(ThrowingCallable operation) {
        assertThatThrownBy(operation)
                .isInstanceOf(ResponseStatusException.class)
                .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private static void assertNotFound(ThrowingCallable operation) {
        assertThatThrownBy(operation)
                .isInstanceOf(ResponseStatusException.class)
                .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }
}
