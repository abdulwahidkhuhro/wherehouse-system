package com.inventory.order.dto;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import com.inventory.order.enums.UnitOfMeasure;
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
public class OrderItemResponse {

    private UUID orderItemId;
    private UUID skuId;
    private String skuCode;
    private String itemDescription;
    private UnitOfMeasure unit;
    private BigDecimal orderedQty;
    private BigDecimal reservedQty;
    private BigDecimal shippedQty;
    private BigDecimal returnedQty;
    private BigDecimal unitPrice;
    private BigDecimal taxRatePct;
    private BigDecimal lineTotal;
    private Map<String, Object> specSnapshot;
}