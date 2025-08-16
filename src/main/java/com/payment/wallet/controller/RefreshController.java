package com.payment.wallet.controller;


import com.payment.wallet.repository.RefreshTokenRepository;
import com.payment.wallet.service.impl.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class RefreshController {

    private final RefreshTokenRepository refreshRepo;
    private final JwtService jwtService;

    public RefreshController(RefreshTokenRepository refreshRepo, JwtService jwtService) {
        this.refreshRepo = refreshRepo;
        this.jwtService = jwtService;
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String,String> body) {
        String refreshToken = body.get("refreshToken");
        return refreshRepo.findByToken(refreshToken)
                .filter(rt -> rt.getExpiryDate().isAfter(Instant.now()))
                .map(rt -> {
                    String newAccess = jwtService.generateAccessToken(rt.getUser());
                    return ResponseEntity.ok(Map.of("accessToken", newAccess));
                })
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of("error","invalid_refresh")));
    }
}
