package com.example.springbootkafkaexample.service;

import com.example.springbootkafkaexample.contract.WishlistRequest;
import com.example.springbootkafkaexample.contract.WishlistResponse;

import java.util.List;

public interface WishlistService {
    WishlistResponse create(WishlistRequest request, String clientId);

    List<WishlistResponse> getAll();

    WishlistResponse getById(String wishlistId);

    WishlistResponse update(String wishlistId, WishlistRequest request, String clientId);

    void delete(String wishlistId, String clientId);
}
