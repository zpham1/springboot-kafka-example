package com.example.springbootkafkaexample.service;

import com.example.springbootkafkaexample.contract.WishlistRequest;
import com.example.springbootkafkaexample.contract.WishlistResponse;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import com.example.springbootkafkaexample.mapper.WishlistDtoMapper;
import com.example.springbootkafkaexample.repository.WishlistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;

    public WishlistServiceImpl(WishlistRepository wishlistRepository) {
        this.wishlistRepository = wishlistRepository;
    }

    @Override
    public WishlistResponse create(WishlistRequest request) {
        requireText(request.customerId(), "customerId");
        requireText(request.wishlistName(), "wishlistName");
        requireText(request.createChannel(), "createChannel");

        Instant now = Instant.now();
        WishlistEntity wishlist = WishlistEntity.builder()
                .wishlistId(UUID.randomUUID().toString())
                .customerId(request.customerId())
                .wishlistName(request.wishlistName())
                .wishlistDescription(request.wishlistDescription())
                .agentRemarks(request.agentRemarks())
                .wishlistRemarks(request.wishlistRemarks())
                .wishlistStatus(request.wishlistStatus())
                .createChannel(request.createChannel())
                .updatedChannel(request.updatedChannel())
                .createdTimestamp(Timestamp.from(now))
                .lastUpdatedTimestamp(request.updatedChannel() == null ? null : Timestamp.from(now))
                .build();

        return WishlistDtoMapper.toResponse(wishlistRepository.save(wishlist));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WishlistResponse> getAll() {
        return wishlistRepository.findAll().stream()
                .map(WishlistDtoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WishlistResponse getById(String wishlistId) {
        return WishlistDtoMapper.toResponse(findWishlist(wishlistId));
    }

    @Override
    public WishlistResponse update(String wishlistId, WishlistRequest request) {
        requireText(request.customerId(), "customerId");
        requireText(request.wishlistName(), "wishlistName");

        WishlistEntity wishlist = findWishlist(wishlistId);
        wishlist.setCustomerId(request.customerId());
        wishlist.setWishlistName(request.wishlistName());
        wishlist.setWishlistDescription(request.wishlistDescription());
        wishlist.setAgentRemarks(request.agentRemarks());
        wishlist.setWishlistRemarks(request.wishlistRemarks());
        wishlist.setWishlistStatus(request.wishlistStatus());
        wishlist.setUpdatedChannel(request.updatedChannel());
        wishlist.setLastUpdatedTimestamp(Timestamp.from(Instant.now()));

        return WishlistDtoMapper.toResponse(wishlistRepository.save(wishlist));
    }

    @Override
    public void delete(String wishlistId) {
        wishlistRepository.delete(findWishlist(wishlistId));
    }

    private WishlistEntity findWishlist(String wishlistId) {
        WishlistEntity wishlist = wishlistRepository.findByWishlistId(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Wishlist not found: " + wishlistId);
        }
        return wishlist;
    }

    private static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
    }
}
