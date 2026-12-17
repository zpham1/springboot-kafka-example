package com.example.springbootkafkaexample.audit.mapper;

import com.example.springbootkafkaexample.audit.model.AuditOperations;
import com.example.springbootkafkaexample.audit.model.AuditOperationType;
import com.example.springbootkafkaexample.audit.model.UpdateOperationDetails;
import com.example.springbootkafkaexample.audit.model.WishlistAudit;
import com.example.springbootkafkaexample.audit.model.WishlistItemAudit;
import com.example.springbootkafkaexample.audit.model.WishlistItemOperation;
import com.example.springbootkafkaexample.audit.model.WishlistOperation;
import com.example.springbootkafkaexample.entity.WishlistEntity;
import com.example.springbootkafkaexample.entity.WishlistItemAuditTrailEntity;
import com.example.springbootkafkaexample.entity.WishlistItemEntity;
import com.example.springbootkafkaexample.repository.WishlistAuditTrailRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Component
public class AuditMapper {

    private final WishlistAuditTrailRepository auditTrailRepository;
    private final JsonMapper jsonMapper;

    public AuditMapper(WishlistAuditTrailRepository auditTrailRepository, JsonMapper jsonMapper) {
        this.auditTrailRepository = auditTrailRepository;
        this.jsonMapper = jsonMapper;
    }

    @Transactional
    public WishlistItemAuditTrailEntity saveAudit(WishlistAudit audit) {
        return auditTrailRepository.save(toAuditTrailEntity(audit));
    }

    public WishlistAudit mapWishlistAudit(
            WishlistEntity wishlist,
            AuditOperationType operation,
            WishlistItemEntity affectedItem,
            WishlistEntity previousWishlist,
            WishlistItemEntity previousItem
    ) {
        WishlistAudit audit = toWishlistAudit(wishlist, operation, affectedItem);
        AuditOperations operations = createOperations(
                operation, audit, wishlist, affectedItem, previousWishlist, previousItem
        );
        audit.setChangeTx(jsonMapper.writeValueAsString(operations));

        WishlistAudit currentSnapshot = toWishlistAudit(wishlist, operation, affectedItem);
        currentSnapshot.setChangeTx(audit.getChangeTx());
        audit.setCurrentWishlistListTx(jsonMapper.writeValueAsString(currentSnapshot));

        if (previousWishlist != null) {
            WishlistAudit previousSnapshot = toWishlistAudit(previousWishlist, operation, previousItem);
            audit.setPreviousWishlistListTx(jsonMapper.writeValueAsString(previousSnapshot));
        }
        return audit;
    }

    private static String fallbackChannel(WishlistAudit audit) {
        return audit.getUpdatedChannel() != null ? audit.getUpdatedChannel() : audit.getCreatedChannel();
    }

    private static WishlistItemAudit toWishlistItemAudit(WishlistItemEntity item) {
        WishlistItemAudit audit = new WishlistItemAudit();
        audit.setItemId(item.getItemId());
        audit.setItemSourceId(item.getItemSourceId());
        audit.setItemLOB(item.getItemLOB());
        audit.setItemSource(item.getItemSourceCode());
        audit.setItemNotes(item.getItemNotes());
        audit.setCreatedChannel(item.getCreateChannel());
        audit.setUpdatedChannel(item.getUpdatedChannel());
        audit.setCreateTimestamp(toAuditTimestamp(item.getCreatedTimestamp()));
        audit.setLastUpdatedTimestamp(toAuditTimestamp(item.getLastUpdatedTimestamp()));
        return audit;
    }

    private static String operationChannel(
            AuditOperationType operation,
            WishlistEntity wishlist,
            WishlistItemEntity affectedItem
    ) {
        if (operation == AuditOperationType.CREATE_WISHLIST) {
            return wishlist.getCreateChannel();
        }
        if (operation == AuditOperationType.ADD_ITEM && affectedItem != null) {
            return affectedItem.getCreateChannel();
        }
        if ((operation == AuditOperationType.UPDATE_ITEM || operation == AuditOperationType.DELETE_ITEM)
                && affectedItem != null) {
            return affectedItem.getUpdatedChannel() != null
                    ? affectedItem.getUpdatedChannel()
                    : affectedItem.getCreateChannel();
        }
        return wishlist.getUpdatedChannel() != null
                ? wishlist.getUpdatedChannel()
                : wishlist.getCreateChannel();
    }

    public static WishlistItemAuditTrailEntity toAuditTrailEntity(WishlistAudit audit) {
        return WishlistItemAuditTrailEntity.builder()
                .channelId(audit.getOperationChannel() != null
                        ? audit.getOperationChannel()
                        : fallbackChannel(audit))
                .customerId(audit.getCustomerId())
                .wishlistId(audit.getWishlistId())
                .operationType(audit.getOperation())
                .changeValTx(audit.getChangeTx())
                .currentWishlistListTx(audit.getCurrentWishlistListTx())
                .previousWishlistListTx(audit.getPreviousWishlistListTx())
                .createdTimestamp(toTimestamp(isCreateOperation(audit.getOperation())
                        ? audit.getLastUpdatedTimestamp()
                        : audit.getAuditTimestamp() != null
                                ? audit.getAuditTimestamp()
                                : audit.getCreateTimestamp()))
                .lastUpdatedTimestamp(toTimestamp(audit.getLastUpdatedTimestamp()))
                .build();
    }

    private static boolean isCreateOperation(String operation) {
        return AuditOperationType.CREATE_WISHLIST.name().equals(operation)
                || AuditOperationType.ADD_ITEM.name().equals(operation);
    }

    public static WishlistEntity toWishlistEntity(WishlistAudit audit) {
        WishlistEntity wishlist = WishlistEntity.builder()
                .wishlistId(audit.getWishlistId())
                .customerId(audit.getCustomerId())
                .wishlistName(audit.getWishlistName())
                .wishlistDescription(audit.getWishlistDescription())
                .agentRemarks(audit.getAgentRemarks())
                .wishlistRemarks(audit.getWishlistRemarks())
                .wishlistStatus(audit.getWishlistStatus())
                .createChannel(audit.getCreatedChannel())
                .updatedChannel(audit.getUpdatedChannel())
                .createdTimestamp(toTimestamp(audit.getCreateTimestamp()))
                .lastUpdatedTimestamp(toTimestamp(audit.getLastUpdatedTimestamp()))
                .items(new LinkedHashSet<>())
                .build();

        if (audit.getWishlistItems() != null) {
            for (WishlistItemAudit itemAudit : audit.getWishlistItems()) {
                wishlist.getItems().add(toWishlistItemEntity(itemAudit, wishlist));
            }
        }
        return wishlist;
    }

    public static WishlistAudit toWishlistAudit(WishlistItemAuditTrailEntity auditTrail) {
        WishlistAudit audit = new WishlistAudit();
        audit.setWishlistId(auditTrail.getWishlistId());
        audit.setCustomerId(auditTrail.getCustomerId());
        audit.setOperation(auditTrail.getOperationType());
        audit.setUpdatedChannel(auditTrail.getChannelId());
        audit.setCreateTimestamp(toAuditTimestamp(auditTrail.getCreatedTimestamp()));
        audit.setLastUpdatedTimestamp(toAuditTimestamp(auditTrail.getLastUpdatedTimestamp()));
        return audit;
    }

    public static WishlistAudit toWishlistAudit(
            WishlistEntity wishlist,
            AuditOperationType operation,
            WishlistItemEntity affectedItem
    ) {
        WishlistAudit audit = new WishlistAudit();
        audit.setWishlistId(wishlist.getWishlistId());
        audit.setCustomerId(wishlist.getCustomerId());
        audit.setWishlistName(wishlist.getWishlistName());
        audit.setWishlistDescription(wishlist.getWishlistDescription());
        audit.setAgentRemarks(wishlist.getAgentRemarks());
        audit.setWishlistRemarks(wishlist.getWishlistRemarks());
        audit.setWishlistStatus(wishlist.getWishlistStatus());
        audit.setCreatedChannel(wishlist.getCreateChannel());
        audit.setUpdatedChannel(wishlist.getUpdatedChannel());
        audit.setCreateTimestamp(toAuditTimestamp(wishlist.getCreatedTimestamp()));
        Timestamp lastUpdatedTimestamp = affectedItem == null
                ? wishlist.getLastUpdatedTimestamp()
                : affectedItem.getLastUpdatedTimestamp();
        audit.setLastUpdatedTimestamp(toAuditTimestamp(lastUpdatedTimestamp));
        audit.setOperation(operation.name());
        audit.setOperationChannel(operationChannel(operation, wishlist, affectedItem));
        audit.setAuditTimestamp(Instant.now().toString());

        Set<WishlistItemAudit> items = new LinkedHashSet<>();
        if (wishlist.getItems() != null) {
            for (WishlistItemEntity item : wishlist.getItems()) {
                items.add(toWishlistItemAudit(item));
            }
        }
        if (affectedItem != null
                && items.stream().noneMatch(item -> Objects.equals(item.getItemId(), affectedItem.getItemId()))) {
            items.add(toWishlistItemAudit(affectedItem));
        }
        audit.setWishlistItems(items);
        return audit;
    }

    public static WishlistItemAuditTrailEntity toAuditTrailEntity(String wishlistId) {
        return WishlistItemAuditTrailEntity.builder()
                .wishlistId(wishlistId)
                .build();
    }

    public static AuditOperations updateWishlistAuditHistory(
            WishlistAudit audit,
            WishlistEntity previousWishlist
    ) {
        List<UpdateOperationDetails> changes = new ArrayList<>();
        addChange(changes, "customerId", previousWishlist.getCustomerId(), audit.getCustomerId());
        addChange(changes, "wishlistName", previousWishlist.getWishlistName(), audit.getWishlistName());
        addChange(changes, "wishlistDescription", previousWishlist.getWishlistDescription(),
                audit.getWishlistDescription());
        addChange(changes, "agentRemarks", previousWishlist.getAgentRemarks(), audit.getAgentRemarks());
        addChange(changes, "wishlistRemarks", previousWishlist.getWishlistRemarks(), audit.getWishlistRemarks());
        addChange(changes, "wishlistStatus", previousWishlist.getWishlistStatus(), audit.getWishlistStatus());

        AuditOperations operations = new AuditOperations();
        operations.setOperationType(audit.getOperation());
        operations.setUpdateOperationDetails(changes);
        return operations;
    }

    public static AuditOperations updateWishlistItemAuditHistory(
            WishlistAudit audit,
            WishlistItemEntity previousItem,
            WishlistItemEntity currentItem
    ) {
        List<UpdateOperationDetails> changes = new ArrayList<>();
        addChange(changes, "itemSourceId", previousItem.getItemSourceId(), currentItem.getItemSourceId());
        addChange(changes, "itemLOB", previousItem.getItemLOB(), currentItem.getItemLOB());
        addChange(changes, "itemSourceCode", previousItem.getItemSourceCode(), currentItem.getItemSourceCode());
        addChange(changes, "itemNotes", previousItem.getItemNotes(), currentItem.getItemNotes());

        AuditOperations operations = new AuditOperations();
        operations.setOperationType(audit.getOperation());
        operations.setUpdateItemOperationDetails(changes);
        return operations;
    }

    private static AuditOperations createOperations(
            AuditOperationType operation,
            WishlistAudit audit,
            WishlistEntity wishlist,
            WishlistItemEntity affectedItem,
            WishlistEntity previousWishlist,
            WishlistItemEntity previousItem
    ) {
        AuditOperations operations = operation == AuditOperationType.UPDATE_WISHLIST && previousWishlist != null
                ? updateWishlistAuditHistory(audit, previousWishlist)
                : operation == AuditOperationType.UPDATE_ITEM && previousItem != null
                    ? updateWishlistItemAuditHistory(audit, previousItem, affectedItem)
                    : new AuditOperations();
        operations.setOperationType(operation.name());
        switch (operation) {
            case CREATE_WISHLIST -> operations.setCreateWishlistOperation(
                    new WishlistOperation(wishlist.getWishlistId()));
            case UPDATE_WISHLIST -> operations.setUpdateWishlistOperation(
                    new WishlistOperation(wishlist.getWishlistId()));
            case DELETE_WISHLIST -> operations.setDeleteWishlistOperation(
                    new WishlistOperation(wishlist.getWishlistId()));
            case ADD_ITEM -> operations.setAddItemOperation(
                    new WishlistItemOperation(affectedItem.getItemId()));
            case UPDATE_ITEM -> operations.setUpdateItemOperation(
                    new WishlistItemOperation(affectedItem.getItemId()));
            case DELETE_ITEM -> operations.setDeleteItemOperation(
                    new WishlistItemOperation(affectedItem.getItemId()));
        }
        return operations;
    }

    private static WishlistItemEntity toWishlistItemEntity(WishlistItemAudit audit, WishlistEntity wishlist) {
        return WishlistItemEntity.builder()
                .itemId(audit.getItemId())
                .wishlist(wishlist)
                .itemSourceId(audit.getItemSourceId())
                .itemLOB(audit.getItemLOB())
                .itemSourceCode(audit.getItemSource())
                .itemNotes(audit.getItemNotes())
                .createChannel(audit.getCreatedChannel())
                .updatedChannel(audit.getUpdatedChannel())
                .createdTimestamp(toTimestamp(audit.getCreateTimestamp()))
                .lastUpdatedTimestamp(toTimestamp(audit.getLastUpdatedTimestamp()))
                .build();
    }

    private static void addChange(
            List<UpdateOperationDetails> changes,
            String fieldName,
            String previousValue,
            String newValue
    ) {
        if (!Objects.equals(previousValue, newValue)) {
            changes.add(new UpdateOperationDetails(fieldName, previousValue, newValue));
        }
    }

    private static Timestamp toTimestamp(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Timestamp.from(Instant.parse(value));
        } catch (DateTimeParseException ignored) {
            return Timestamp.valueOf(LocalDateTime.parse(value));
        }
    }

    private static String toAuditTimestamp(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant().toString();
    }
}
