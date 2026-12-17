package com.example.springbootkafkaexample.service;

import com.example.springbootkafkaexample.audit.model.AuditOperationType;
import com.example.springbootkafkaexample.audit.service.AuditService;
import com.example.springbootkafkaexample.contract.WishlistRequest;
import com.example.springbootkafkaexample.contract.WishlistResponse;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import com.example.springbootkafkaexample.mapper.WishlistDtoMapper;
import com.example.springbootkafkaexample.mapper.WishlistMapper;
import com.example.springbootkafkaexample.repository.WishlistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final AuditService auditService;

    public WishlistServiceImpl(WishlistRepository wishlistRepository, AuditService auditService) {
        this.wishlistRepository = wishlistRepository;
        this.auditService = auditService;
    }

    @Override
    public WishlistResponse create(WishlistRequest request, String clientId) {
        requireText(request.customerId(), "customerId");
        requireText(request.wishlistName(), "wishlistName");
        requireText(clientId, "clientId");

        WishlistEntity wishlist = WishlistMapper.toEntity(request, clientId);
        WishlistEntity savedWishlist = wishlistRepository.save(wishlist);
        auditService.processAudit(AuditOperationType.CREATE_WISHLIST, savedWishlist, null, null, null);
        return WishlistDtoMapper.toResponse(savedWishlist);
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
    public WishlistResponse update(String wishlistId, WishlistRequest request, String clientId) {
        requireText(request.customerId(), "customerId");
        requireText(request.wishlistName(), "wishlistName");
        requireText(clientId, "clientId");

        WishlistEntity wishlist = findWishlist(wishlistId);
        WishlistEntity previousWishlist = WishlistMapper.copyEntity(wishlist);
        WishlistMapper.updateEntity(wishlist, request, clientId);

        WishlistEntity savedWishlist = wishlistRepository.save(wishlist);
        auditService.processAudit(
                AuditOperationType.UPDATE_WISHLIST, savedWishlist, null, previousWishlist, null
        );
        return WishlistDtoMapper.toResponse(savedWishlist);
    }

    @Override
    public void delete(String wishlistId, String clientId) {
        requireText(clientId, "clientId");
        WishlistEntity wishlist = findWishlist(wishlistId);
        WishlistMapper.markDeleted(wishlist, clientId);
        wishlistRepository.delete(wishlist);
        auditService.processAudit(AuditOperationType.DELETE_WISHLIST, wishlist, null, null, null);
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
