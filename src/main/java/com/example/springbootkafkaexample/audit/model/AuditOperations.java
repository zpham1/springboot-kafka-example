package com.example.springbootkafkaexample.audit.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class AuditOperations {
    private String operationType;
    private String changeTx;

    @JsonProperty("create_wishlist")
    private WishlistOperation createWishlistOperation;

    @JsonProperty("update_wishlist")
    private WishlistOperation updateWishlistOperation;

    @JsonProperty("delete_wishlist")
    private WishlistOperation deleteWishlistOperation;

    @JsonProperty("add_item")
    private WishlistItemOperation addItemOperation;

    @JsonProperty("update_item")
    private WishlistItemOperation updateItemOperation;

    @JsonProperty("delete_item")
    private WishlistItemOperation deleteItemOperation;

    @JsonProperty("update_wishlist_history")
    private List<UpdateOperationDetails> updateOperationDetails;

    @JsonProperty("update_item_history")
    private List<UpdateOperationDetails> updateItemOperationDetails;
}
