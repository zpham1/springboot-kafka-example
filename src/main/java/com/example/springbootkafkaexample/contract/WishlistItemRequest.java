package com.example.springbootkafkaexample.contract;

public record WishlistItemRequest(
        String itemSourceId,
        String itemLOB,
        String itemSourceCode,
        String itemNotes,
        String createChannel,
        String updatedChannel
) {
}
