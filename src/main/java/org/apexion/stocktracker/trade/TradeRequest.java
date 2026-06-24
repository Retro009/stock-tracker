package org.apexion.stocktracker.trade;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TradeRequest(
        @NotBlank @Size(max = 20) String symbol,
        @NotNull TradeType tradeType,
        @NotNull @DecimalMin(value = "0.0001") BigDecimal quantity,
        @NotNull @DecimalMin(value = "0.0") BigDecimal pricePerQty,
        @NotNull LocalDate tradeDate,
        @Size(max = 500) String notes
) {
}
