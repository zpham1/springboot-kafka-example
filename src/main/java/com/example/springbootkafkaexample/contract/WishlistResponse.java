package com.example.springbootkafkaexample.contract;

import java.time.Instant;
import java.util.List;

public record WishlistResponse(
        String wishlistId,
        String customerId,
        String wishlistName,
        String wishlistDescription,
        String agentRemarks,
        String wishlistRemarks,
        String wishlistStatus,
        String createChannel,
        String updatedChannel,
        Instant createdTimestamp,
        Instant lastUpdatedTimestamp,
        List<WishlistItemResponse> items
) {
    public WishlistResponse {
        items = List.copyOf(items);
    }
}
