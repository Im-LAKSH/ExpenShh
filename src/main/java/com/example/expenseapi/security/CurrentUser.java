package com.example.expenseapi.security;

import com.example.expenseapi.entity.User;
import com.example.expenseapi.exception.UnauthorizedException;
import com.example.expenseapi.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

    private final UserRepository userRepository;

    public CurrentUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthenticatedUser requirePrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUser principal)) {
            throw new UnauthorizedException("Authentication required");
        }
        return principal;
    }

    public Long requireUserId() {
        return requirePrincipal().userId();
    }

    public User requireUserEntity() {
        Long id = requireUserId();
        return userRepository.findById(id)
                .orElseThrow(() -> new UnauthorizedException("Account no longer exists"));
    }
}
