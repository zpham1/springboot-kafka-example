package com.example.springbootkafkaexample.repository;

import com.example.springbootkafkaexample.entity.WishlistEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistRepository extends JpaRepository<WishlistEntity, String> {
}
