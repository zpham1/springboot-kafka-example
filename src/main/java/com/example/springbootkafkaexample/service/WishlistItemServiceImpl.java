package com.example.springbootkafkaexample.service;

import com.example.springbootkafkaexample.audit.model.AuditOperationType;
import com.example.springbootkafkaexample.audit.service.AuditService;
import com.example.springbootkafkaexample.contract.WishlistItemRequest;
import com.example.springbootkafkaexample.contract.WishlistItemResponse;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import com.example.springbootkafkaexample.entity.WishlistItemEntity;
import com.example.springbootkafkaexample.mapper.WishlistDtoMapper;
import com.example.springbootkafkaexample.mapper.WishlistMapper;
import com.example.springbootkafkaexample.repository.WishlistItemRepository;
import com.example.springbootkafkaexample.repository.WishlistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;

@Service
@Transactional
public class WishlistItemServiceImpl implements WishlistItemService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final AuditService auditService;

    public WishlistItemServiceImpl(
            WishlistRepository wishlistRepository,
            WishlistItemRepository wishlistItemRepository,
            AuditService auditService
    ) {
        this.wishlistRepository = wishlistRepository;
        this.wishlistItemRepository = wishlistItemRepository;
        this.auditService = auditService;
    }

    @Override
    public WishlistItemResponse create(String wishlistId, WishlistItemRequest request, String clientId) {
        WishlistEntity wishlist = findWishlist(wishlistId);
        requireText(clientId, "clientId");

        WishlistItemEntity item = WishlistMapper.toEntity(wishlist, request, clientId);

        WishlistItemEntity savedItem = wishlistItemRepository.save(item);
        if (wishlist.getItems() == null) {
            wishlist.setItems(new HashSet<>());
        }
        wishlist.getItems().add(savedItem);

        auditService.processAudit(AuditOperationType.ADD_ITEM, wishlist, savedItem, null, null);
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
    public WishlistItemResponse update(String itemId, WishlistItemRequest request, String clientId) {
        requireText(clientId, "clientId");
        WishlistItemEntity item = findItem(itemId);
        WishlistEntity previousWishlist = WishlistMapper.copyEntity(item.getWishlist());
        WishlistItemEntity previousItem = WishlistMapper.copyEntity(item, previousWishlist);
        WishlistMapper.updateEntity(item, request, clientId);

        WishlistItemEntity savedItem = wishlistItemRepository.save(item);
        auditService.processAudit(
                AuditOperationType.UPDATE_ITEM,
                savedItem.getWishlist(),
                savedItem,
                previousWishlist,
                previousItem
        );
        return WishlistDtoMapper.toResponse(savedItem);
    }

    @Override
    public void delete(String itemId, String clientId) {
        requireText(clientId, "clientId");
        WishlistItemEntity item = findItem(itemId);
        WishlistMapper.markDeleted(item, clientId);
        wishlistItemRepository.delete(item);
        auditService.processAudit(AuditOperationType.DELETE_ITEM, item.getWishlist(), item, null, null);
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
