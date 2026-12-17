package com.example.springbootkafkaexample.mapper;

import com.example.springbootkafkaexample.contract.WishlistItemRequest;
import com.example.springbootkafkaexample.contract.WishlistRequest;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import com.example.springbootkafkaexample.entity.WishlistItemEntity;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.UUID;

public final class WishlistMapper {

    private WishlistMapper() {
    }

    public static WishlistEntity toEntity(WishlistRequest request, String clientId) {
        Instant now = Instant.now();
        return WishlistEntity.builder()
                .wishlistId(UUID.randomUUID().toString())
                .customerId(request.customerId())
                .wishlistName(request.wishlistName())
                .wishlistDescription(request.wishlistDescription())
                .agentRemarks(request.agentRemarks())
                .wishlistRemarks(request.wishlistRemarks())
                .wishlistStatus(request.wishlistStatus())
                .createChannel(clientId)
                .updatedChannel(clientId)
                .createdTimestamp(Timestamp.from(now))
                .lastUpdatedTimestamp(Timestamp.from(now))
                .build();
    }

    public static void updateEntity(WishlistEntity wishlist, WishlistRequest request, String clientId) {
        wishlist.setCustomerId(request.customerId());
        wishlist.setWishlistName(request.wishlistName());
        wishlist.setWishlistDescription(request.wishlistDescription());
        wishlist.setAgentRemarks(request.agentRemarks());
        wishlist.setWishlistRemarks(request.wishlistRemarks());
        wishlist.setWishlistStatus(request.wishlistStatus());
        wishlist.setUpdatedChannel(clientId);
        wishlist.setLastUpdatedTimestamp(Timestamp.from(Instant.now()));
    }

    public static WishlistItemEntity toEntity(
            WishlistEntity wishlist,
            WishlistItemRequest request,
            String clientId
    ) {
        Instant now = Instant.now();
        return WishlistItemEntity.builder()
                .itemId(UUID.randomUUID().toString())
                .wishlist(wishlist)
                .itemSourceId(request.itemSourceId())
                .itemLOB(request.itemLOB())
                .itemSourceCode(request.itemSourceCode())
                .itemNotes(request.itemNotes())
                .createChannel(clientId)
                .updatedChannel(clientId)
                .createdTimestamp(Timestamp.from(now))
                .lastUpdatedTimestamp(Timestamp.from(now))
                .build();
    }

    public static void updateEntity(WishlistItemEntity item, WishlistItemRequest request, String clientId) {
        item.setItemSourceId(request.itemSourceId());
        item.setItemLOB(request.itemLOB());
        item.setItemSourceCode(request.itemSourceCode());
        item.setItemNotes(request.itemNotes());
        item.setUpdatedChannel(clientId);
        item.setLastUpdatedTimestamp(Timestamp.from(Instant.now()));
    }

    public static void markDeleted(WishlistEntity wishlist, String updatedChannel) {
        wishlist.setUpdatedChannel(updatedChannel);
        wishlist.setLastUpdatedTimestamp(Timestamp.from(Instant.now()));
    }

    public static void markDeleted(WishlistItemEntity item, String updatedChannel) {
        item.setUpdatedChannel(updatedChannel);
        item.setLastUpdatedTimestamp(Timestamp.from(Instant.now()));
    }

    public static WishlistEntity copyEntity(WishlistEntity source) {
        WishlistEntity copy = WishlistEntity.builder()
                .wishlistId(source.getWishlistId())
                .customerId(source.getCustomerId())
                .wishlistName(source.getWishlistName())
                .wishlistDescription(source.getWishlistDescription())
                .agentRemarks(source.getAgentRemarks())
                .wishlistRemarks(source.getWishlistRemarks())
                .wishlistStatus(source.getWishlistStatus())
                .createChannel(source.getCreateChannel())
                .updatedChannel(source.getUpdatedChannel())
                .createdTimestamp(source.getCreatedTimestamp())
                .lastUpdatedTimestamp(source.getLastUpdatedTimestamp())
                .items(new LinkedHashSet<>())
                .build();
        if (source.getItems() != null) {
            source.getItems().stream()
                    .map(item -> copyEntity(item, copy))
                    .forEach(copy.getItems()::add);
        }
        return copy;
    }

    public static WishlistItemEntity copyEntity(WishlistItemEntity source, WishlistEntity wishlist) {
        return WishlistItemEntity.builder()
                .itemId(source.getItemId())
                .wishlist(wishlist)
                .itemSourceId(source.getItemSourceId())
                .itemLOB(source.getItemLOB())
                .itemSourceCode(source.getItemSourceCode())
                .itemNotes(source.getItemNotes())
                .createChannel(source.getCreateChannel())
                .updatedChannel(source.getUpdatedChannel())
                .createdTimestamp(source.getCreatedTimestamp())
                .lastUpdatedTimestamp(source.getLastUpdatedTimestamp())
                .build();
    }
}
