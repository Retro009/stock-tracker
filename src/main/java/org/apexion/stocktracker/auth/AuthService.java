package org.apexion.stocktracker.auth;

import org.apexion.stocktracker.portfolio.Portfolio;
import org.apexion.stocktracker.portfolio.PortfolioRepository;
import org.apexion.stocktracker.user.User;
import org.apexion.stocktracker.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PortfolioRepository portfolioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.portfolioRepository = portfolioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email().toLowerCase())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        User savedUser = userRepository.save(user);
        log.info("{} Registered Successfully", savedUser.getEmail());

        Portfolio portfolio = new Portfolio();
        portfolio.setUser(savedUser);
        portfolio.setName("Default Portfolio");
        portfolio.setBaseCurrency("USD");
        Portfolio savedPortfolio = portfolioRepository.save(portfolio);

        AppUserDetails details = new AppUserDetails(savedUser);
        return buildAuthResponse(details, savedPortfolio);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password())
        );

        User user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Portfolio defaultPortfolio = portfolioRepository.findAllByUserIdOrderByCreatedAtAsc(user.getId()).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Portfolio missing for user"));

        return buildAuthResponse(new AppUserDetails(user), defaultPortfolio);
    }

    private AuthResponse buildAuthResponse(AppUserDetails details, Portfolio portfolio) {
        return new AuthResponse(
                jwtService.generateToken(details),
                new AuthResponse.UserSummary(details.userId(), details.user().getFullName(), details.user().getEmail()),
                new AuthResponse.PortfolioSummary(portfolio.getId(), portfolio.getName(), portfolio.getBaseCurrency())
        );
    }
}
