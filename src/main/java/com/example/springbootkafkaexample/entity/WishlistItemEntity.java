package com.example.springbootkafkaexample.entity;

import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;

@Getter
@Setter
@Builder
@NoArgsConstructor()
@AllArgsConstructor
@Entity(name = "wishlist_item")
@Table(schema = "wishlist_owner")
public class WishlistItemEntity {
    @Id
    @Column(name = "item_id", unique = true, nullable = false, updatable = false)
    private String itemId;

    @ManyToOne
    @JoinColumn(name = "wishlist_id", nullable = false)
    private WishlistEntity wishlist;

    @Column(name = "wishlist_item_srce_id")
    private String itemSourceId;

    @Column(name = "wishlist_item_lob_tx")
    private String itemLOB;

    @Column(name = "wishlist_item_srce_cd")
    private String itemSourceCode;

    @Column(name = "wishlist_item_note_tx")
    private String itemNotes;

    @Column(name = "creat_chan_id", nullable = false)
    private String createChannel;

    @Column(name = "lst_updt_chan_id")
    private String updatedChannel;

    @Column(name = "creat_ts", nullable = false)
    private Timestamp createdTimestamp;

    @Column(name = "lst_updt_ts")
    private Timestamp lastUpdatedTimestamp;
}
