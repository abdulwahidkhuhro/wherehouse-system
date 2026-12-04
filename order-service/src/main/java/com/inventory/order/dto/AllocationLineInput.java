package com.inventory.order.dto;

import com.inventory.order.enums.UnitOfMeasure;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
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
public class AllocationLineInput {

    @NotNull
    private UUID orderItemId;

    @NotNull
    private UUID warehouseId;

    @Size(max = 64)
    private String binLocation;

    @Size(max = 100)
    private String batchOrLotNumber;

    @Size(max = 120)
    private String serialNumber;

    @NotNull
    @DecimalMin(value = "0.001")
    @Digits(integer = 11, fraction = 3)
    private BigDecimal allocatedQty;

    @NotNull
    private UnitOfMeasure unit;
}
