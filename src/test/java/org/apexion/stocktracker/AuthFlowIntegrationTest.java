package org.apexion.stocktracker;

import org.junit.jupiter.api.Test;
import org.apexion.stocktracker.auth.AuthResponse;
import org.apexion.stocktracker.auth.AuthService;
import org.apexion.stocktracker.auth.RegisterRequest;
import org.apexion.stocktracker.portfolio.PortfolioRepository;
import org.apexion.stocktracker.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
class AuthFlowIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PortfolioRepository portfolioRepository;

    @Test
    void registerCreatesDefaultPortfolio() {
        AuthResponse response = authService.register(new RegisterRequest(
                "Jane Doe",
                "jane@example.com",
                "Password123"
        ));

        assertNotNull(response.token());
        assertEquals("jane@example.com", response.user().email());
        assertEquals("Default Portfolio", response.defaultPortfolio().name());
        assertFalse(userRepository.findAll().isEmpty());
        assertFalse(portfolioRepository.findAll().isEmpty());
    }
}
