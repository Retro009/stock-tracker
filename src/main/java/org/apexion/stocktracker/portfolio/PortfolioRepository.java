package org.apexion.stocktracker.portfolio;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {
    List<Portfolio> findAllByUserIdOrderByCreatedAtAsc(Long userId);
    Optional<Portfolio> findByIdAndUserId(Long id, Long userId);
}
