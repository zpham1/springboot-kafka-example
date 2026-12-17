package com.example.springbootkafkaexample.service;

import com.example.springbootkafkaexample.audit.service.AuditService;
import com.example.springbootkafkaexample.audit.model.AuditOperationType;
import com.example.springbootkafkaexample.contract.WishlistRequest;
import com.example.springbootkafkaexample.contract.WishlistResponse;
import com.example.springbootkafkaexample.entity.WishlistEntity;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WishlistServiceImplTest {

    @Mock
    private WishlistRepository wishlistRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private WishlistServiceImpl wishlistService;

    @Test
    void createsWishlistWithGeneratedIdAndTimestamps() {
        WishlistRequest request = new WishlistRequest(
                "customer-1", "Favorites", "Description", "Agent remarks", "Remarks",
                "ACTIVE"
        );
        when(wishlistRepository.save(any(WishlistEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WishlistResponse response = wishlistService.create(request, "web");

        assertThat(UUID.fromString(response.wishlistId())).isNotNull();
        assertThat(response.customerId()).isEqualTo("customer-1");
        assertThat(response.wishlistName()).isEqualTo("Favorites");
        assertThat(response.wishlistDescription()).isEqualTo("Description");
        assertThat(response.agentRemarks()).isEqualTo("Agent remarks");
        assertThat(response.wishlistRemarks()).isEqualTo("Remarks");
        assertThat(response.wishlistStatus()).isEqualTo("ACTIVE");
        assertThat(response.createChannel()).isEqualTo("web");
        assertThat(response.updatedChannel()).isEqualTo(response.createChannel());
        assertThat(response.createdTimestamp()).isNotNull();
        assertThat(response.lastUpdatedTimestamp()).isEqualTo(response.createdTimestamp());
        assertThat(response.items()).isEmpty();
        verify(auditService).processAudit(
                eq(AuditOperationType.CREATE_WISHLIST), any(WishlistEntity.class), isNull(), isNull(), isNull()
        );
    }

    @Test
    void rejectsMissingRequiredWishlistCreateFields() {
        assertBadRequest(() -> wishlistService.create(
                new WishlistRequest(null, "name", null, null, null, null), "web"
        ));
        assertBadRequest(() -> wishlistService.create(
                new WishlistRequest("customer", " ", null, null, null, null), "web"
        ));
        assertBadRequest(() -> wishlistService.create(
                new WishlistRequest("customer", "name", null, null, null, null), " "
        ));
    }

    @Test
    void returnsAllWishlists() {
        when(wishlistRepository.findAll()).thenReturn(List.of(wishlist("wishlist-1", "Favorites")));

        List<WishlistResponse> responses = wishlistService.getAll();

        assertThat(responses).singleElement()
                .satisfies(response -> assertThat(response.wishlistName()).isEqualTo("Favorites"));
    }

    @Test
    void getsWishlistByIdAndReturnsNotFoundWhenMissing() {
        when(wishlistRepository.findByWishlistId("wishlist-1"))
                .thenReturn(wishlist("wishlist-1", "Favorites"));
        when(wishlistRepository.findByWishlistId("missing")).thenReturn(null);

        assertThat(wishlistService.getById("wishlist-1").wishlistName()).isEqualTo("Favorites");
        assertThatThrownBy(() -> wishlistService.getById("missing"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void updatesWishlistAndRefreshesUpdateTimestamp() {
        WishlistEntity wishlist = wishlist("wishlist-1", "Favorites");
        when(wishlistRepository.findByWishlistId("wishlist-1")).thenReturn(wishlist);
        when(wishlistRepository.save(any(WishlistEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        WishlistRequest request = new WishlistRequest(
                "customer-2", "Updated", "Updated description", "New agent remarks",
                "New remarks", "INACTIVE"
        );

        WishlistResponse response = wishlistService.update("wishlist-1", request, "postman");

        assertThat(response.customerId()).isEqualTo("customer-2");
        assertThat(response.wishlistName()).isEqualTo("Updated");
        assertThat(response.wishlistDescription()).isEqualTo("Updated description");
        assertThat(response.agentRemarks()).isEqualTo("New agent remarks");
        assertThat(response.wishlistRemarks()).isEqualTo("New remarks");
        assertThat(response.wishlistStatus()).isEqualTo("INACTIVE");
        assertThat(response.updatedChannel()).isEqualTo("postman");
        assertThat(response.updatedChannel()).isNotEqualTo(wishlist.getCreateChannel());
        assertThat(response.lastUpdatedTimestamp()).isNotNull();
        assertThat(response.lastUpdatedTimestamp()).isNotEqualTo(wishlist.getCreatedTimestamp().toInstant());
        verify(auditService).processAudit(
                eq(AuditOperationType.UPDATE_WISHLIST),
                any(WishlistEntity.class),
                isNull(),
                any(WishlistEntity.class),
                isNull()
        );
    }

    @Test
    void rejectsInvalidOrMissingWishlistUpdates() {
        WishlistRequest invalidRequest = new WishlistRequest(null, "name", null, null, null, null);
        assertBadRequest(() -> wishlistService.update("wishlist-1", invalidRequest, "postman"));

        WishlistRequest blankName = new WishlistRequest("customer", " ", null, null, null, null);
        assertBadRequest(() -> wishlistService.update("wishlist-1", blankName, "postman"));

        WishlistRequest validRequest = new WishlistRequest("customer", "name", null, null, null, null);
        assertBadRequest(() -> wishlistService.update("wishlist-1", validRequest, " "));

        when(wishlistRepository.findByWishlistId("missing")).thenReturn(null);
        assertThatThrownBy(() -> wishlistService.update(
                "missing",
                new WishlistRequest("customer", "name", null, null, null, null),
                "test"
        )).isInstanceOf(ResponseStatusException.class)
                .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void deletesExistingWishlistAndRejectsMissingWishlist() {
        assertBadRequest(() -> wishlistService.delete("wishlist-1", " "));
        when(wishlistRepository.findByWishlistId("wishlist-1"))
                .thenReturn(wishlist("wishlist-1", "Favorites"));
        when(wishlistRepository.findByWishlistId("missing")).thenReturn(null);

        WishlistEntity wishlist = wishlistRepository.findByWishlistId("wishlist-1");
        wishlistService.delete("wishlist-1", "delete-channel");

        verify(wishlistRepository).delete(any(WishlistEntity.class));
        verify(auditService).processAudit(
                eq(AuditOperationType.DELETE_WISHLIST), any(WishlistEntity.class), isNull(), isNull(), isNull()
        );
        assertThat(wishlist.getUpdatedChannel()).isEqualTo("delete-channel");
        assertThat(wishlist.getLastUpdatedTimestamp()).isNotNull();
        assertThatThrownBy(() -> wishlistService.delete("missing", "delete-channel"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    private static WishlistEntity wishlist(String id, String name) {
        return WishlistEntity.builder()
                .wishlistId(id)
                .customerId("customer-1")
                .wishlistName(name)
                .createChannel("test")
                .createdTimestamp(Timestamp.from(Instant.now()))
                .build();
    }

    private static void assertBadRequest(ThrowingCallable operation) {
        assertThatThrownBy(operation)
                .isInstanceOf(ResponseStatusException.class)
                .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
