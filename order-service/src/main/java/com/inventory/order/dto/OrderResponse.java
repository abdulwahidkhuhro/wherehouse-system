package com.inventory.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.inventory.order.enums.OrderStatus;
import com.inventory.order.enums.OrderType;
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
public class OrderResponse {

    private UUID orderId;
    private String orderNumber;
    private String externalReference;
    private OrderType orderType;
    private OrderStatus status;
    private UUID customerId;
    private UUID warehouseId;
    private String currencyCode;
    private BigDecimal subtotalAmount;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private String deliveryAddress;
    private Instant scheduledDeliveryAt;
    private String notes;
    private String createdBy;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant confirmedAt;
    private Instant shippedAt;
    private Instant deliveredAt;
    private Instant cancelledAt;
    private Long version;

    @Builder.Default
    private List<OrderItemResponse> items = new ArrayList<>();
}
