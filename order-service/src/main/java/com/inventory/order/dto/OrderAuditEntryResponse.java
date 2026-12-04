package com.inventory.order.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.inventory.order.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderAuditEntryResponse {

    private UUID historyId;
    private UUID orderId;
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private String actionName;
    private String reason;
    private String actorId;
    private Map<String, Object> metadata;
    private Instant occurredAt;
}
