package org.apexion.stocktracker.portfolio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePortfolioRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 10) String baseCurrency
) {
}
