package org.apexion.stocktracker.holding;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/portfolios/{portfolioId}/holdings")
public class HoldingController {

    private final HoldingService holdingService;

    public HoldingController(HoldingService holdingService) {
        this.holdingService = holdingService;
    }

    @GetMapping
    public List<HoldingResponse> list(@PathVariable Long portfolioId) {
        return holdingService.list(portfolioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HoldingResponse create(@PathVariable Long portfolioId, @Valid @RequestBody HoldingRequest request) {
        return holdingService.create(portfolioId, request);
    }

    @PutMapping("/{holdingId}")
    public HoldingResponse update(
            @PathVariable Long portfolioId,
            @PathVariable Long holdingId,
            @Valid @RequestBody HoldingRequest request
    ) {
        return holdingService.update(portfolioId, holdingId, request);
    }

    @DeleteMapping("/{holdingId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long portfolioId, @PathVariable Long holdingId) {
        holdingService.delete(portfolioId, holdingId);
    }
}
