package com.example.springbootkafkaexample.repository;

import com.example.springbootkafkaexample.entity.WishlistEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;

@Repository
public interface WishlistRepository extends JpaRepository<WishlistEntity, String> {
    @Query(value = "SELECT DISTINCT w FROM wishlist w LEFT JOIN FETCH w.items WHERE w.customerId = :customerId")
    List<WishlistEntity> findAllWishlistByCustomerId(String customerId);

    @Query(value = "SELECT COUNT(w) FROM wishlist w WHERE w.customerId = :customerId")
    Long getWishlistCountByCustomerId(String customerId);

    @Query(value = "SELECT w FROM wishlist w WHERE w.customerId = :customerId AND w.wishlistId = :wishlistId")
    WishlistEntity findWishlistEnitityByCustomerIDAndWishlistId(String customerId, String wishlistId);

    @Query(value = "SELECT DISTINCT w FROM wishlist w LEFT JOIN FETCH w.items WHERE w.wishlistId = :wishlistId")
    WishlistEntity findByWishlistId(String wishlistId);

    @Modifying
    @Transactional
    @Query(value = "UPDATE wishlist w SET w.lastUpdatedTimestamp = :lastUpdatedTimestamp WHERE w.wishlistId = :wishlistId")
    void updateWishlistLastUpdateTimestamp(@Param("wishlistId") String wishlistId, @Param("lastUpdatedTimestamp") Timestamp lastUpdatedTimestamp);
}
