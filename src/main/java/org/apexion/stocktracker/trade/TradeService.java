package org.apexion.stocktracker.trade;

import org.apexion.stocktracker.common.ResourceNotFoundException;
import org.apexion.stocktracker.portfolio.Portfolio;
import org.apexion.stocktracker.portfolio.PortfolioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class TradeService {

    private final TradeRepository tradeRepository;
    private final PortfolioService portfolioService;

    public TradeService(TradeRepository tradeRepository, PortfolioService portfolioService) {
        this.tradeRepository = tradeRepository;
        this.portfolioService = portfolioService;
    }

    public List<TradeResponse> list(Long portfolioId, LocalDate tradeDate) {
        Portfolio portfolio = portfolioService.getOwnedPortfolio(portfolioId);
        List<Trade> trades = tradeDate == null
                ? tradeRepository.findAllByPortfolioIdOrderByTradeDateDescCreatedAtDesc(portfolio.getId())
                : tradeRepository.findAllByPortfolioIdAndTradeDateOrderByCreatedAtDesc(portfolio.getId(), tradeDate);
        return trades.stream().map(TradeResponse::from).toList();
    }

    @Transactional
    public TradeResponse create(Long portfolioId, TradeRequest request) {
        Portfolio portfolio = portfolioService.getOwnedPortfolio(portfolioId);
        Trade trade = new Trade();
        trade.setPortfolio(portfolio);
        apply(trade, request);
        return TradeResponse.from(tradeRepository.save(trade));
    }

    @Transactional
    public TradeResponse update(Long portfolioId, Long tradeId, TradeRequest request) {
        portfolioService.getOwnedPortfolio(portfolioId);
        Trade trade = tradeRepository.findByIdAndPortfolioId(tradeId, portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Trade not found"));
        apply(trade, request);
        return TradeResponse.from(tradeRepository.save(trade));
    }

    @Transactional
    public void delete(Long portfolioId, Long tradeId) {
        portfolioService.getOwnedPortfolio(portfolioId);
        Trade trade = tradeRepository.findByIdAndPortfolioId(tradeId, portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Trade not found"));
        tradeRepository.delete(trade);
    }

    private void apply(Trade trade, TradeRequest request) {
        trade.setSymbol(request.symbol().trim());
        trade.setTradeType(request.tradeType());
        trade.setQuantity(request.quantity());
        trade.setPricePerQty(request.pricePerQty());
        trade.setTotalAmount(request.pricePerQty().multiply(request.quantity()).setScale(4, RoundingMode.HALF_UP));
        trade.setTradeDate(request.tradeDate());
        trade.setNotes(request.notes());
    }
}
