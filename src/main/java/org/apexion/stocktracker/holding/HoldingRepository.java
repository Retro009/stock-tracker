package org.apexion.stocktracker.holding;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HoldingRepository extends JpaRepository<Holding, Long> {
    List<Holding> findAllByPortfolioIdOrderBySymbolAsc(Long portfolioId);
    Optional<Holding> findByIdAndPortfolioId(Long id, Long portfolioId);
}
