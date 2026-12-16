package com.example.springbootkafkaexample.mapper;

import com.example.springbootkafkaexample.contract.WishlistItemResponse;
import com.example.springbootkafkaexample.contract.WishlistResponse;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import com.example.springbootkafkaexample.entity.WishlistItemEntity;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

public final class WishlistDtoMapper {

    private WishlistDtoMapper() {
    }

    public static WishlistResponse toResponse(WishlistEntity wishlist) {
        List<WishlistItemResponse> items = wishlist.getItems() == null
                ? List.of()
                : wishlist.getItems().stream().map(WishlistDtoMapper::toResponse).toList();

        return new WishlistResponse(
                wishlist.getWishlistId(),
                wishlist.getCustomerId(),
                wishlist.getWishlistName(),
                wishlist.getWishlistDescription(),
                wishlist.getAgentRemarks(),
                wishlist.getWishlistRemarks(),
                wishlist.getWishlistStatus(),
                wishlist.getCreateChannel(),
                wishlist.getUpdatedChannel(),
                toInstant(wishlist.getCreatedTimestamp()),
                toInstant(wishlist.getLastUpdatedTimestamp()),
                items
        );
    }

    public static WishlistItemResponse toResponse(WishlistItemEntity item) {
        return new WishlistItemResponse(
                item.getItemId(),
                item.getWishlist().getWishlistId(),
                item.getItemSourceId(),
                item.getItemLOB(),
                item.getItemSourceCode(),
                item.getItemNotes(),
                item.getCreateChannel(),
                item.getUpdatedChannel(),
                toInstant(item.getCreatedTimestamp()),
                toInstant(item.getLastUpdatedTimestamp())
        );
    }

    private static Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
