package com.example.springbootkafkaexample.audit.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WishlistItemAudit {
    private String itemId;
    private String itemSourceId;
    private String itemLOB;
    private String itemSource;
    private String itemNotes;
    private String createdChannel;
    private String updatedChannel;
    private String createTimestamp;
    private String lastUpdatedTimestamp;
}
