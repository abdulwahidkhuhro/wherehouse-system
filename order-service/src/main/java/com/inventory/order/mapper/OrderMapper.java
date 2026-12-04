package com.inventory.order.mapper;

import java.util.List;

import com.inventory.order.dto.OrderAuditEntryResponse;
import com.inventory.order.dto.OrderItemResponse;
import com.inventory.order.dto.OrderResponse;
import com.inventory.order.entities.Order;
import com.inventory.order.entities.OrderHistory;
import com.inventory.order.entities.OrderItem;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderResponse toOrderResponse(Order order) {
        List<OrderItemResponse> itemDtos = order.getItems().stream()
                .map(this::toOrderItemResponse)
                .toList();

        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .orderNumber(order.getOrderNumber())
                .externalReference(order.getExternalReference())
                .orderType(order.getOrderType())
                .status(order.getStatus())
                .customerId(order.getCustomerId())
                .warehouseId(order.getWarehouseId())
                .currencyCode(order.getCurrencyCode())
                .subtotalAmount(order.getSubtotalAmount())
                .taxAmount(order.getTaxAmount())
                .discountAmount(order.getDiscountAmount())
                .totalAmount(order.getTotalAmount())
                .deliveryAddress(order.getDeliveryAddress())
                .scheduledDeliveryAt(order.getScheduledDeliveryAt())
                .notes(order.getNotes())
                .createdBy(order.getCreatedBy())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .confirmedAt(order.getConfirmedAt())
                .shippedAt(order.getShippedAt())
                .deliveredAt(order.getDeliveredAt())
                .cancelledAt(order.getCancelledAt())
                .version(order.getVersion())
                .items(itemDtos)
                .build();
    }

    public OrderItemResponse toOrderItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .orderItemId(item.getOrderItemId())
                .skuId(item.getSkuId())
                .skuCode(item.getSkuCode())
                .itemDescription(item.getItemDescription())
                .unit(item.getUnit())
                .orderedQty(item.getOrderedQty())
                .reservedQty(item.getReservedQty())
                .shippedQty(item.getShippedQty())
                .returnedQty(item.getReturnedQty())
                .unitPrice(item.getUnitPrice())
                .taxRatePct(item.getTaxRatePct())
                .lineTotal(item.getLineTotal())
                .specSnapshot(item.getSpecSnapshot())
                .build();
    }

    public OrderAuditEntryResponse toAuditResponse(OrderHistory entry) {
        return OrderAuditEntryResponse.builder()
                .historyId(entry.getHistoryId())
                .orderId(entry.getOrder().getOrderId())
                .previousStatus(entry.getPreviousStatus())
                .newStatus(entry.getNewStatus())
                .actionName(entry.getActionName())
                .reason(entry.getReason())
                .actorId(entry.getActorId())
                .metadata(entry.getMetadata())
                .occurredAt(entry.getOccurredAt())
                .build();
    }
}