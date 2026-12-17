package com.example.springbootkafkaexample.audit.model;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class WishlistItemOperation {
    private String itemId;
}
