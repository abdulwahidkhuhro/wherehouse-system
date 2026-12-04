package com.inventory.order.entities;

import com.inventory.order.enums.UnitOfMeasure;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "order_items")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "order_item_id", nullable = false, updatable = false)
    private UUID orderItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "sku_id", nullable = false)
    private UUID skuId;

    @Column(name = "sku_code", length = 64, nullable = false)
    private String skuCode;

    @Column(name = "item_description", length = 255, nullable = false)
    private String itemDescription;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "unit", columnDefinition = "unit_of_measure_enum", nullable = false)
    private UnitOfMeasure unit;

    @Column(name = "ordered_qty", precision = 14, scale = 3, nullable = false)
    private BigDecimal orderedQty;

    @Column(name = "reserved_qty", precision = 14, scale = 3, nullable = false)
    private BigDecimal reservedQty = BigDecimal.ZERO;

    @Column(name = "shipped_qty", precision = 14, scale = 3, nullable = false)
    private BigDecimal shippedQty = BigDecimal.ZERO;

    @Column(name = "returned_qty", precision = 14, scale = 3, nullable = false)
    private BigDecimal returnedQty = BigDecimal.ZERO;

    @Column(name = "unit_price", precision = 14, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "tax_rate_pct", precision = 5, scale = 2, nullable = false)
    private BigDecimal taxRatePct = BigDecimal.ZERO;

    @Column(name = "line_total", precision = 14, scale = 2, nullable = false)
    private BigDecimal lineTotal;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "spec_snapshot", columnDefinition = "jsonb")
    private Map<String, Object> specSnapshot;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "orderItem", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItemAllocation> allocations = new ArrayList<>();

    public void addAllocation(OrderItemAllocation allocation) {
        allocations.add(allocation);
        allocation.setOrderItem(this);
        allocation.setOrderId(this.order != null ? this.order.getOrderId() : null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderItem that)) return false;
        return orderItemId != null && Objects.equals(orderItemId, that.orderItemId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}