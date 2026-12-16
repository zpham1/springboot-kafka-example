package com.example.springbootkafkaexample.contract;

import java.time.Instant;

public record WishlistItemResponse(
        String itemId,
        String wishlistId,
        String itemSourceId,
        String itemLOB,
        String itemSourceCode,
        String itemNotes,
        String createChannel,
        String updatedChannel,
        Instant createdTimestamp,
        Instant lastUpdatedTimestamp
) {
}
