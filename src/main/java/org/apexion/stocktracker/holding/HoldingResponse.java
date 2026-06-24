package org.apexion.stocktracker.holding;

import java.math.BigDecimal;
import java.time.Instant;

public record HoldingResponse(
        Long id,
        String symbol,
        BigDecimal quantity,
        BigDecimal totalCost,
        BigDecimal averageCostPerQty,
        Instant updatedAt
) {
    public static HoldingResponse from(Holding holding) {
        return new HoldingResponse(
                holding.getId(),
                holding.getSymbol(),
                holding.getQuantity(),
                holding.getTotalCost(),
                holding.getAverageCostPerQty(),
                holding.getUpdatedAt()
        );
    }
}
