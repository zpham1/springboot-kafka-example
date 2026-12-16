package com.example.springbootkafkaexample.contract;

public record WishlistRequest(
        String customerId,
        String wishlistName,
        String wishlistDescription,
        String agentRemarks,
        String wishlistRemarks,
        String wishlistStatus,
        String createChannel,
        String updatedChannel
) {
}
