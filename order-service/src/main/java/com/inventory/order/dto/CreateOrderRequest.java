package com.inventory.order.dto;

import com.inventory.order.enums.OrderType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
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
public class CreateOrderRequest {

    @Size(max = 100)
    private String externalReference;

    @NotNull
    private OrderType orderType;

    private UUID customerId;

    @NotNull
    private UUID warehouseId;

    @Size(min = 3, max = 3)
    private String currencyCode;

    @DecimalMin(value = "0.00")
    @Digits(integer = 12, fraction = 2)
    private BigDecimal discountAmount;

    private String deliveryAddress;

    private Instant scheduledDeliveryAt;

    private String notes;

    @NotEmpty
    @Valid
    @Builder.Default
    private List<OrderItemInput> items = new ArrayList<>();
}