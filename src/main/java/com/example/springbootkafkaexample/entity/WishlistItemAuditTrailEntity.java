package com.example.springbootkafkaexample.entity;

import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;

@Getter
@Setter
@Builder
@NoArgsConstructor()
@AllArgsConstructor
@Entity(name = "wishlist_item_aud")
@Table(schema = "wishlist_owner")
public class WishlistItemAuditTrailEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "wishlist_item_aud_id", unique = true, nullable = false)
    private Integer wishlistItemAuditId;

    @Column(name = "chan_id", nullable = false)
    private String channelId;

    @Column(name = "cust_id", nullable = false)
    private String customerId;

    @Column(name = "agnt_id")
    private String agentId;

    @Column(name = "wishlist_id", nullable = false)
    private String wishlistId;

    @Column(name = "updt_type_nm", nullable = false)
    private String operationType;

    @Column(name = "chng_val_tx", columnDefinition = "TEXT")
    private String changeValTx;

    @Column(name = "crnt_wishlist_list_tx", columnDefinition = "TEXT")
    private String currentWishlistListTx;

    @Column(name = "prev_wishlist_list_tx", columnDefinition = "TEXT")
    private String previousWishlistListTx;

    @Column(name = "creat_ts", nullable = false)
    private Timestamp createdTimestamp;

    @Column(name = "lst_updt_ts")
    private Timestamp lastUpdatedTimestamp;
}
