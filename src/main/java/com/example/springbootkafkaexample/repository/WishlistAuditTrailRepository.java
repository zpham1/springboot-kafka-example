package com.example.springbootkafkaexample.repository;

import com.example.springbootkafkaexample.entity.WishlistItemAuditTrailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface WishlistAuditTrailRepository extends JpaRepository<WishlistItemAuditTrailEntity, Integer> {
    @Query(value = "SELECT MAX(wat.wishlistItemAuditId) FROM wishlist_item_aud wat")
    Integer getMaxWishlistAuditId();

    @Query(value = "SELECT wat FROM wishlist_item_aud wat WHERE wat.wishlistId = :wishlistId")
    WishlistItemAuditTrailEntity findWishlistAuditTrailEntityByWishlistId(String wishlistId);
}
