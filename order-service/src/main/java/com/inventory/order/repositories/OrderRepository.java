package com.inventory.order.repositories;

import com.inventory.order.entities.Order;
import com.inventory.order.enums.OrderStatus;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID>, JpaSpecificationExecutor<Order> {

    boolean existsByOrderNumber(String orderNumber);

    Optional<Order> findByOrderNumberAndIsArchivedFalse(String orderNumber);

    Optional<Order> findByExternalReferenceAndIsArchivedFalse(String externalReference);

    @EntityGraph(attributePaths = {"items"})
    @Query("SELECT o FROM Order o WHERE o.orderId = :orderId AND o.isArchived = false")
    Optional<Order> findWithItemsById(@Param("orderId") UUID orderId);

    @EntityGraph(attributePaths = {"items", "history"})
    @Query("SELECT o FROM Order o WHERE o.orderId = :orderId AND o.isArchived = false")
    Optional<Order> findFullAggregateById(@Param("orderId") UUID orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.orderId = :orderId AND o.isArchived = false")
    Optional<Order> findByIdForUpdate(@Param("orderId") UUID orderId);

    long countByStatusAndIsArchivedFalse(OrderStatus status);
}