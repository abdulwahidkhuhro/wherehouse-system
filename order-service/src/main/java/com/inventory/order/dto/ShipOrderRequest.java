package com.inventory.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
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
public class ShipOrderRequest {

    @NotBlank
    @Size(max = 100)
    private String shipmentReference;

    @Size(max = 100)
    private String carrierName;

    private Instant shippedAt;

    private String notes;
}
