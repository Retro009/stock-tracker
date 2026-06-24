package org.apexion.stocktracker.trade;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TradeRepository extends JpaRepository<Trade, Long> {
    List<Trade> findAllByPortfolioIdOrderByTradeDateDescCreatedAtDesc(Long portfolioId);
    List<Trade> findAllByPortfolioIdAndTradeDateOrderByCreatedAtDesc(Long portfolioId, LocalDate tradeDate);
    Optional<Trade> findByIdAndPortfolioId(Long id, Long portfolioId);
}
