package org.apexion.stocktracker.auth;

public record AuthResponse(
        String token,
        UserSummary user,
        PortfolioSummary defaultPortfolio
) {
    public record UserSummary(Long id, String fullName, String email) {}
    public record PortfolioSummary(Long id, String name, String baseCurrency) {}
}
