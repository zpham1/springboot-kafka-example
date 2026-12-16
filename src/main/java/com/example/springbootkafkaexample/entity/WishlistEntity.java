package com.example.springbootkafkaexample.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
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

}
