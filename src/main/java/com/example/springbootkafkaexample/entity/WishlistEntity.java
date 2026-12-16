package com.example.springbootkafkaexample.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor()
@AllArgsConstructor
@Entity(name = "wishlist")
@Table(schema = "wishlist_owner")
public class WishlistEntity {

    @Id
    @Column(name = "wishlist_id", unique = true, nullable = false, updatable = false)
    private String wishlistId;

    @Column(name = "cust_id", nullable = false)
    private String customerId;

    @Column(name = "wishlist_nm", nullable = false)
    private String wishlistName;

    @Column(name = "wishlist_ds")
    private String wishlistDescription;

    @Column(name = "agnt_rmrk_tx")
    private String agentRemarks;

    @Column(name = "wishlist_rmrk_tx")
    private String wishlistRemarks;

    @Column(name = "wishlist_sta_tx")
    private String wishlistStatus;

    @Column(name = "creat_chan_id", nullable = false)
    private String createChannel;

    @Column(name = "lst_updt_chan_id")
    private String updatedChannel;

    @Column(name = "creat_ts", nullable = false)
    private Timestamp createdTimestamp;

    @Column(name = "lst_updt_ts")
    private Timestamp lastUpdatedTimestamp;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, mappedBy = "wishlist", orphanRemoval = true)
    @Builder.Default
    private Set<WishlistItemEntity> items = new HashSet<>();
}
