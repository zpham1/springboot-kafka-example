package com.example.springbootkafkaexample.service;

import com.example.springbootkafkaexample.contract.WishlistItemRequest;
import com.example.springbootkafkaexample.contract.WishlistItemResponse;

import java.util.List;

public interface WishlistItemService {
    WishlistItemResponse create(String wishlistId, WishlistItemRequest request, String clientId);

    List<WishlistItemResponse> getAll(String wishlistId);

    WishlistItemResponse getById(String itemId);

    WishlistItemResponse update(String itemId, WishlistItemRequest request, String clientId);

    void delete(String itemId, String clientId);
}
