package org.apexion.stocktracker.holding;

import org.apexion.stocktracker.common.ResourceNotFoundException;
import org.apexion.stocktracker.portfolio.Portfolio;
import org.apexion.stocktracker.portfolio.PortfolioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class HoldingService {

    private final HoldingRepository holdingRepository;
    private final PortfolioService portfolioService;

    public HoldingService(HoldingRepository holdingRepository, PortfolioService portfolioService) {
        this.holdingRepository = holdingRepository;
        this.portfolioService = portfolioService;
    }

    public List<HoldingResponse> list(Long portfolioId) {
        Portfolio portfolio = portfolioService.getOwnedPortfolio(portfolioId);
        return holdingRepository.findAllByPortfolioIdOrderBySymbolAsc(portfolio.getId()).stream()
                .map(HoldingResponse::from)
                .toList();
    }

    @Transactional
    public HoldingResponse create(Long portfolioId, HoldingRequest request) {
        Portfolio portfolio = portfolioService.getOwnedPortfolio(portfolioId);
        Holding holding = new Holding();
        holding.setPortfolio(portfolio);
        apply(holding, request);
        return HoldingResponse.from(holdingRepository.save(holding));
    }

    @Transactional
    public HoldingResponse update(Long portfolioId, Long holdingId, HoldingRequest request) {
        portfolioService.getOwnedPortfolio(portfolioId);
        Holding holding = holdingRepository.findByIdAndPortfolioId(holdingId, portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Holding not found"));
        apply(holding, request);
        return HoldingResponse.from(holdingRepository.save(holding));
    }

    @Transactional
    public void delete(Long portfolioId, Long holdingId) {
        portfolioService.getOwnedPortfolio(portfolioId);
        Holding holding = holdingRepository.findByIdAndPortfolioId(holdingId, portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Holding not found"));
        holdingRepository.delete(holding);
    }

    private void apply(Holding holding, HoldingRequest request) {
        holding.setSymbol(request.symbol().trim());
        holding.setQuantity(request.quantity());
        holding.setTotalCost(request.totalCost());
        holding.setAverageCostPerQty(calculateAverageCost(request.totalCost(), request.quantity()));
    }

    private BigDecimal calculateAverageCost(BigDecimal totalCost, BigDecimal quantity) {
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        return totalCost.divide(quantity, 4, RoundingMode.HALF_UP);
    }
}
