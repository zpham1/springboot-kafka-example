package com.example.springbootkafkaexample.service;

import com.example.springbootkafkaexample.contract.WishlistItemRequest;
import com.example.springbootkafkaexample.contract.WishlistItemResponse;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import com.example.springbootkafkaexample.entity.WishlistItemEntity;
import com.example.springbootkafkaexample.mapper.WishlistDtoMapper;
import com.example.springbootkafkaexample.repository.WishlistItemRepository;
import com.example.springbootkafkaexample.repository.WishlistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class WishlistItemServiceImpl implements WishlistItemService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;

    public WishlistItemServiceImpl(
            WishlistRepository wishlistRepository,
            WishlistItemRepository wishlistItemRepository
    ) {
        this.wishlistRepository = wishlistRepository;
        this.wishlistItemRepository = wishlistItemRepository;
    }

    @Override
    public WishlistItemResponse create(String wishlistId, WishlistItemRequest request) {
        WishlistEntity wishlist = findWishlist(wishlistId);
        requireText(request.createChannel(), "createChannel");

        Instant now = Instant.now();
        WishlistItemEntity item = WishlistItemEntity.builder()
                .itemId(UUID.randomUUID().toString())
                .wishlist(wishlist)
                .itemSourceId(request.itemSourceId())
                .itemLOB(request.itemLOB())
                .itemSourceCode(request.itemSourceCode())
                .itemNotes(request.itemNotes())
                .createChannel(request.createChannel())
                .updatedChannel(request.updatedChannel())
                .createdTimestamp(Timestamp.from(now))
                .lastUpdatedTimestamp(request.updatedChannel() == null ? null : Timestamp.from(now))
                .build();

        WishlistItemEntity savedItem = wishlistItemRepository.save(item);
        if (wishlist.getItems() == null) {
            wishlist.setItems(new HashSet<>());
        }
        wishlist.getItems().add(savedItem);

        return WishlistDtoMapper.toResponse(savedItem);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WishlistItemResponse> getAll(String wishlistId) {
        WishlistEntity wishlist = findWishlist(wishlistId);
        return (wishlist.getItems() == null ? List.<WishlistItemEntity>of() : wishlist.getItems()).stream()
                .map(WishlistDtoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WishlistItemResponse getById(String itemId) {
        return WishlistDtoMapper.toResponse(findItem(itemId));
    }

    @Override
    public WishlistItemResponse update(String itemId, WishlistItemRequest request) {
        WishlistItemEntity item = findItem(itemId);
        item.setItemSourceId(request.itemSourceId());
        item.setItemLOB(request.itemLOB());
        item.setItemSourceCode(request.itemSourceCode());
        item.setItemNotes(request.itemNotes());
        item.setUpdatedChannel(request.updatedChannel());
        item.setLastUpdatedTimestamp(Timestamp.from(Instant.now()));

        return WishlistDtoMapper.toResponse(wishlistItemRepository.save(item));
    }

    @Override
    public void delete(String itemId) {
        wishlistItemRepository.delete(findItem(itemId));
    }

    private WishlistEntity findWishlist(String wishlistId) {
        WishlistEntity wishlist = wishlistRepository.findByWishlistId(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Wishlist not found: " + wishlistId);
        }
        return wishlist;
    }

    private WishlistItemEntity findItem(String itemId) {
        return wishlistItemRepository.findById(itemId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wishlist item not found: " + itemId)
        );
    }

    private static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
    }
}
