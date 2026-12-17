package com.example.springbootkafkaexample.audit.model;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class WishlistAudit {
    private String wishlistId;
    private String customerId;
    private String wishlistName;
    private String wishlistDescription;
    private String agentRemarks;
    private String wishlistRemarks;
    private String wishlistStatus;
    private String operation;
    private String operationChannel;
    private String auditTimestamp;
    private String changeTx;
    private String currentWishlistListTx;
    private String previousWishlistListTx;
    private String createdChannel;
    private String updatedChannel;
    private String createTimestamp;
    private String lastUpdatedTimestamp;
    private Set<WishlistItemAudit> wishlistItems;
}
