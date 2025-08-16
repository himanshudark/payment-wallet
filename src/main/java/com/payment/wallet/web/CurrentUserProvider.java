package com.payment.wallet.web;

import com.payment.wallet.entity.User;
import com.payment.wallet.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {
    private final UserRepository userRepo;

    public CurrentUserProvider(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) throw new IllegalStateException("No auth");
        return userRepo.findByUsername(auth.getName()).orElseThrow();
    }
}