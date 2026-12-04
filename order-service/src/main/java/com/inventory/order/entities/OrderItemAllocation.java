package com.inventory.order.entities;

import com.inventory.order.enums.UnitOfMeasure;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

@Entity
@Table(name = "order_item_allocations")
@Getter
@Setter
public class OrderItemAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "allocation_id", nullable = false, updatable = false)
    private UUID allocationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_item_id", nullable = false)
    private OrderItem orderItem;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;

    @Column(name = "bin_location", length = 64)
    private String binLocation;

    @Column(name = "batch_or_lot_number", length = 100)
    private String batchOrLotNumber;

    @Column(name = "serial_number", length = 120)
    private String serialNumber;

    @Column(name = "allocated_qty", precision = 14, scale = 3, nullable = false)
    private BigDecimal allocatedQty;

    @Enumerated(EnumType.STRING)
    @JdbcType(org.hibernate.dialect.type.PostgreSQLEnumJdbcType.class)
    @Column(name = "unit", columnDefinition = "unit_of_measure_enum", nullable = false)
    private UnitOfMeasure unit;

    @Column(name = "shipment_reference", length = 100)
    private String shipmentReference;

    @Column(name = "allocated_at", nullable = false, updatable = false)
    private Instant allocatedAt = Instant.now();

    @Column(name = "dispatched_at")
    private Instant dispatchedAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderItemAllocation that)) return false;
        return allocationId != null && Objects.equals(allocationId, that.allocationId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}