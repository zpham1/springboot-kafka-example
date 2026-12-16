package com.example.springbootkafkaexample.controller;

import com.example.springbootkafkaexample.contract.MessageResponse;
import com.example.springbootkafkaexample.contract.WishlistItemRequest;
import com.example.springbootkafkaexample.contract.WishlistItemResponse;
import com.example.springbootkafkaexample.contract.WishlistRequest;
import com.example.springbootkafkaexample.contract.WishlistResponse;
import com.example.springbootkafkaexample.service.WishlistItemService;
import com.example.springbootkafkaexample.service.WishlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RequestMapping("/api/wishlists")
@RestController
public class WishlistController {

    private final WishlistService wishlistService;
    private final WishlistItemService wishlistItemService;

    public WishlistController(WishlistService wishlistService, WishlistItemService wishlistItemService) {
        this.wishlistService = wishlistService;
        this.wishlistItemService = wishlistItemService;
    }

    @GetMapping("/health")
    public String health() {
        return "Readiness probe received. Service is up and running.";
    }

    @PostMapping
    public ResponseEntity<WishlistResponse> createWishlist(@RequestBody WishlistRequest request) {
        WishlistResponse wishlist = wishlistService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{wishlistId}")
                .buildAndExpand(wishlist.wishlistId())
                .toUri();
        return ResponseEntity.created(location).body(wishlist);
    }

    @GetMapping
    public List<WishlistResponse> getWishlists() {
        return wishlistService.getAll();
    }

    @GetMapping("/{wishlistId}")
    public WishlistResponse getWishlist(@PathVariable String wishlistId) {
        return wishlistService.getById(wishlistId);
    }

    @PutMapping("/{wishlistId}")
    public WishlistResponse updateWishlist(
            @PathVariable String wishlistId,
            @RequestBody WishlistRequest request
    ) {
        return wishlistService.update(wishlistId, request);
    }

    @DeleteMapping("/{wishlistId}")
    public ResponseEntity<MessageResponse> deleteWishlist(@PathVariable String wishlistId) {
        wishlistService.delete(wishlistId);
        return ResponseEntity.ok(new MessageResponse("Wishlist deleted successfully"));
    }

    @PostMapping("/{wishlistId}/items")
    public ResponseEntity<WishlistItemResponse> createWishlistItem(
            @PathVariable String wishlistId,
            @RequestBody WishlistItemRequest request
    ) {
        WishlistItemResponse item = wishlistItemService.create(wishlistId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/wishlists/items/{itemId}")
                .buildAndExpand(item.itemId())
                .toUri();
        return ResponseEntity.created(location).body(item);
    }

    @GetMapping("/{wishlistId}/items")
    public List<WishlistItemResponse> getWishlistItems(@PathVariable String wishlistId) {
        return wishlistItemService.getAll(wishlistId);
    }

    @GetMapping("/items/{itemId}")
    public WishlistItemResponse getWishlistItem(@PathVariable String itemId) {
        return wishlistItemService.getById(itemId);
    }

    @PutMapping("/items/{itemId}")
    public WishlistItemResponse updateWishlistItem(
            @PathVariable String itemId,
            @RequestBody WishlistItemRequest request
    ) {
        return wishlistItemService.update(itemId, request);
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<MessageResponse> deleteWishlistItem(@PathVariable String itemId) {
        wishlistItemService.delete(itemId);
        return ResponseEntity.ok(new MessageResponse("Wishlist item deleted successfully"));
    }
}
