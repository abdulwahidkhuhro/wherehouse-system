package com.inventory.order.dto;

import com.inventory.order.enums.UnitOfMeasure;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Map;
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
public class AddOrderItemRequest {

    @NotNull
    private UUID skuId;

    @NotBlank
    @Size(max = 64)
    private String skuCode;

    @NotBlank
    @Size(max = 255)
    private String itemDescription;

    @NotNull
    private UnitOfMeasure unit;

    @NotNull
    @DecimalMin(value = "0.001")
    @Digits(integer = 11, fraction = 3)
    private BigDecimal quantity;

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 12, fraction = 2)
    private BigDecimal unitPrice;

    @DecimalMin(value = "0.00")
    @Digits(integer = 3, fraction = 2)
    private BigDecimal taxRatePct;

    private Map<String, Object> specSnapshot;
}
