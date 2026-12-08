package com.inventory.order.repositories;

import java.util.List;
import java.util.UUID;

import com.inventory.order.entities.OrderItemAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface OrderItemAllocationRepository extends JpaRepository<OrderItemAllocation, UUID> {

    List<OrderItemAllocation> findByOrderIdOrderByAllocatedAtAsc(UUID orderId);

    List<OrderItemAllocation> findByOrderItem_OrderItemId(UUID orderItemId);

    @Query("SELECT a FROM OrderItemAllocation a WHERE a.batchOrLotNumber = :batchOrLotNumber")
    List<OrderItemAllocation> findByBatchOrLotNumber(@Param("batchOrLotNumber") String batchOrLotNumber);

    List<OrderItemAllocation> findBySerialNumber(String serialNumber);

    boolean existsBySerialNumberAndDispatchedAtIsNull(String serialNumber);
}