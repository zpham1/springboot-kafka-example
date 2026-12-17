package com.example.springbootkafkaexample;

import com.example.springbootkafkaexample.repository.WishlistRepository;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SpringbootKafkaExampleApplicationTests {

    @Autowired
    private WishlistRepository wishlistRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void savesAndLoadsWishlist() {
        WishlistEntity savedWishlistEntity = wishlistRepository.saveAndFlush(WishlistEntity.builder()
                .wishlistId("test-wishlist")
                .customerId("test-customer")
                .wishlistName("Favorites")
                .createChannel("test")
                .createdTimestamp(Timestamp.from(Instant.now()))
                .build());

        WishlistEntity loadedWishlistEntity = wishlistRepository.findById(savedWishlistEntity.getWishlistId()).orElseThrow();

        assertThat(loadedWishlistEntity.getWishlistName()).isEqualTo("Favorites");
    }

}
