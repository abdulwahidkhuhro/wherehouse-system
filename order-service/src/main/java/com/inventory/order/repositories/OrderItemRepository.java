package com.inventory.order.repositories;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.inventory.order.entities.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    List<OrderItem> findByOrder_OrderIdOrderByCreatedAtAsc(UUID orderId);

    Optional<OrderItem> findByOrderItemIdAndOrder_OrderId(UUID orderItemId, UUID orderId);

    Optional<OrderItem> findByOrder_OrderIdAndSkuId(UUID orderId, UUID skuId);

    @Query("""
            SELECT COALESCE(SUM(i.reservedQty), 0)
            FROM OrderItem i
            WHERE i.skuId = :skuId
              AND i.order.warehouseId = :warehouseId
              AND i.order.isArchived = false
              AND i.order.status IN (
                  com.inventory.order.enums.OrderStatus.CONFIRMED,
                  com.inventory.order.enums.OrderStatus.ALLOCATED,
                  com.inventory.order.enums.OrderStatus.PARTIALLY_SHIPPED
              )
            """)
    BigDecimal sumActiveReservedQuantity(
            @Param("skuId") UUID skuId,
            @Param("warehouseId") UUID warehouseId);
}