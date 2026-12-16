package com.example.springbootkafkaexample.repository;

import com.example.springbootkafkaexample.entity.WishlistItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItemEntity, String> {
    @Query(value = "SELECT DISTINCT wi FROM wishlist_item wi WHERE wi.wishlist.wishlistId IN (SELECT distinct w.wishlistId FROM wishlist w WHERE w.customerId = :customerId) AND wi.itemSourceId = :itemSourceId AND wi.itemLOB = :itemLob AND wi.itemSourceCode = :itemSource")
    List<WishlistItemEntity> findDuplicateItems(final String customerId, final String itemSourceId, final String itemLob, final String itemSource);

    @Query(value = "SELECT EXISTS(SELECT 1 FROM wishlist_item wi JOIN wishlist w ON wi.wishlist.wishlistId = w.wishlistId WHERE w.customerId = :customerId AND wi.itemSourceId = :itemSourceId AND wi.itemLOB = :itemLob AND wi.itemSourceCode = :itemSource)")
    boolean findDuplicateItemsForCustomer(final String customerId, final String itemSourceId, final String itemLob, final String itemSource);

    @Query(value = "SELECT COUNT(wi) FROM wishlist_item wi WHERE wi.wishlist.wishlistId = :wishlistId")
    Long findByWishlistId(final String wishlistId);
}
