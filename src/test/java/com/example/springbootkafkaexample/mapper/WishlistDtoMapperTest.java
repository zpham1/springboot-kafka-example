package com.example.springbootkafkaexample.mapper;

import com.example.springbootkafkaexample.contract.WishlistItemResponse;
import com.example.springbootkafkaexample.contract.WishlistResponse;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import com.example.springbootkafkaexample.entity.WishlistItemEntity;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class WishlistDtoMapperTest {

    @Test
    void mapsWishlistAndItsItemsToResponses() {
        Instant created = Instant.parse("2026-01-02T03:04:05Z");
        Instant updated = Instant.parse("2026-01-03T03:04:05Z");
        WishlistEntity wishlist = WishlistEntity.builder()
                .wishlistId("wishlist-1")
                .customerId("customer-1")
                .wishlistName("Favorites")
                .wishlistDescription("Things I like")
                .agentRemarks("Agent")
                .wishlistRemarks("Wishlist")
                .wishlistStatus("ACTIVE")
                .createChannel("web")
                .updatedChannel("postman")
                .createdTimestamp(Timestamp.from(created))
                .lastUpdatedTimestamp(Timestamp.from(updated))
                .build();
        WishlistItemEntity item = WishlistItemEntity.builder()
                .itemId("item-1")
                .wishlist(wishlist)
                .itemSourceId("product-1")
                .itemLOB("retail")
                .itemSourceCode("SKU-1")
                .itemNotes("Blue")
                .createChannel("web")
                .updatedChannel("postman")
                .createdTimestamp(Timestamp.from(created))
                .lastUpdatedTimestamp(Timestamp.from(updated))
                .build();
        wishlist.setItems(Set.of(item));

        WishlistResponse response = WishlistDtoMapper.toResponse(wishlist);

        assertThat(response.wishlistId()).isEqualTo("wishlist-1");
        assertThat(response.customerId()).isEqualTo("customer-1");
        assertThat(response.wishlistName()).isEqualTo("Favorites");
        assertThat(response.wishlistDescription()).isEqualTo("Things I like");
        assertThat(response.agentRemarks()).isEqualTo("Agent");
        assertThat(response.wishlistRemarks()).isEqualTo("Wishlist");
        assertThat(response.wishlistStatus()).isEqualTo("ACTIVE");
        assertThat(response.createChannel()).isEqualTo("web");
        assertThat(response.updatedChannel()).isEqualTo("postman");
        assertThat(response.createdTimestamp()).isEqualTo(created);
        assertThat(response.lastUpdatedTimestamp()).isEqualTo(updated);
        assertThat(response.items()).singleElement().satisfies(mappedItem -> {
            assertThat(mappedItem.itemId()).isEqualTo("item-1");
            assertThat(mappedItem.wishlistId()).isEqualTo("wishlist-1");
            assertThat(mappedItem.itemSourceId()).isEqualTo("product-1");
            assertThat(mappedItem.itemLOB()).isEqualTo("retail");
            assertThat(mappedItem.itemSourceCode()).isEqualTo("SKU-1");
            assertThat(mappedItem.itemNotes()).isEqualTo("Blue");
            assertThat(mappedItem.createChannel()).isEqualTo("web");
            assertThat(mappedItem.updatedChannel()).isEqualTo("postman");
            assertThat(mappedItem.createdTimestamp()).isEqualTo(created);
            assertThat(mappedItem.lastUpdatedTimestamp()).isEqualTo(updated);
        });
    }

    @Test
    void mapsNullTimestampsAndEmptyOrNullWishlistItems() {
        WishlistEntity wishlist = WishlistEntity.builder()
                .wishlistId("wishlist-1")
                .items(null)
                .build();
        WishlistItemEntity item = WishlistItemEntity.builder()
                .itemId("item-1")
                .wishlist(wishlist)
                .build();

        WishlistResponse wishlistResponse = WishlistDtoMapper.toResponse(wishlist);
        WishlistItemResponse itemResponse = WishlistDtoMapper.toResponse(item);

        assertThat(wishlistResponse.createdTimestamp()).isNull();
        assertThat(wishlistResponse.lastUpdatedTimestamp()).isNull();
        assertThat(wishlistResponse.items()).isEmpty();
        assertThat(itemResponse.createdTimestamp()).isNull();
        assertThat(itemResponse.lastUpdatedTimestamp()).isNull();
    }
}
