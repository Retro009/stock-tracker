package org.apexion.stocktracker.portfolio;

public record PortfolioResponse(
        Long id,
        String name,
        String baseCurrency
) {
    public static PortfolioResponse from(Portfolio portfolio) {
        return new PortfolioResponse(portfolio.getId(), portfolio.getName(), portfolio.getBaseCurrency());
    }
}
