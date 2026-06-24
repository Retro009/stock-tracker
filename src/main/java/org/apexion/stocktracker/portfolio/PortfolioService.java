package org.apexion.stocktracker.portfolio;

import org.apexion.stocktracker.common.ResourceNotFoundException;
import org.apexion.stocktracker.security.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final CurrentUserService currentUserService;

    public PortfolioService(PortfolioRepository portfolioRepository, CurrentUserService currentUserService) {
        this.portfolioRepository = portfolioRepository;
        this.currentUserService = currentUserService;
    }

    public List<PortfolioResponse> getCurrentUserPortfolios() {
        return portfolioRepository.findAllByUserIdOrderByCreatedAtAsc(currentUserService.userId()).stream()
                .map(PortfolioResponse::from)
                .toList();
    }

    @Transactional
    public PortfolioResponse createPortfolio(CreatePortfolioRequest request) {
        Portfolio portfolio = new Portfolio();
        portfolio.setUser(currentUserService.user());
        portfolio.setName(request.name().trim());
        portfolio.setBaseCurrency(request.baseCurrency().trim().toUpperCase());
        return PortfolioResponse.from(portfolioRepository.save(portfolio));
    }

    public Portfolio getOwnedPortfolio(Long portfolioId) {
        return portfolioRepository.findByIdAndUserId(portfolioId, currentUserService.userId())
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found"));
    }
}
