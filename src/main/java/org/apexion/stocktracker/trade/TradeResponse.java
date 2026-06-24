package org.apexion.stocktracker.trade;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;

public record TradeResponse(
        Long id,
        String symbol,
        TradeType tradeType,
        BigDecimal quantity,
        BigDecimal pricePerQty,
        BigDecimal totalAmount,
        LocalDate tradeDate,
        String notes,
        Instant createdAt
) {
    public static TradeResponse from(Trade trade) {
        return new TradeResponse(
                trade.getId(),
                trade.getSymbol(),
                trade.getTradeType(),
                trade.getQuantity(),
                trade.getPricePerQty(),
                trade.getTotalAmount(),
                trade.getTradeDate(),
                trade.getNotes(),
                trade.getCreatedAt()
        );
    }
}
