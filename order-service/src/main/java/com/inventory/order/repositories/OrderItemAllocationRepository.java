package com.inventory.order.repositories;

import java.util.List;
import java.util.UUID;

import com.inventory.order.entities.OrderItemAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemAllocationRepository extends JpaRepository<OrderItemAllocation, UUID> {

    List<OrderItemAllocation> findByOrderIdOrderByAllocatedAtAsc(UUID orderId);

    List<OrderItemAllocation> findByOrderItem_OrderItemId(UUID orderItemId);

    List<OrderItemAllocation> findByBatchOrLotNumber(String batchOrLotNumber);

    List<OrderItemAllocation> findBySerialNumber(String serialNumber);

    boolean existsBySerialNumberAndDispatchedAtIsNull(String serialNumber);
}