package com.inventory.order.repositories;

import java.util.List;
import java.util.UUID;

import com.inventory.order.entities.OrderHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderHistoryRepository extends JpaRepository<OrderHistory, UUID> {

    List<OrderHistory> findByOrder_OrderIdOrderByOccurredAtDesc(UUID orderId);
}