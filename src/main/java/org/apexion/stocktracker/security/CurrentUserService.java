package org.apexion.stocktracker.security;

import org.apexion.stocktracker.auth.AppUserDetails;
import org.apexion.stocktracker.user.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    public Long userId() {
        return userDetails().userId();
    }

    public User user() {
        return userDetails().user();
    }

    private AppUserDetails userDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (AppUserDetails) authentication.getPrincipal();
    }
}
