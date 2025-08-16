package com.payment.wallet.controller;


import com.payment.wallet.dto.request.LoginRequest;
import com.payment.wallet.dto.request.RegisterRequest;
import com.payment.wallet.dto.response.AuthResponse;
import com.payment.wallet.entity.RefreshToken;
import com.payment.wallet.entity.User;
import com.payment.wallet.repository.RefreshTokenRepository;
import com.payment.wallet.repository.UserRepository;
import com.payment.wallet.service.impl.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepo;
    private final RefreshTokenRepository refreshRepo;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.refresh-expiration-ms}")
    private long refreshMs;


    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (userRepo.existsByUsername(req.getUsername())) {
            return ResponseEntity.badRequest().body(Map.of("error","username taken"));
        }
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(encoder.encode(req.getPassword()));
        u.setRole("ROLE_USER");
        userRepo.save(u);
        return ResponseEntity.ok(Map.of("status","registered"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );

        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        User user = userRepo.findByUsername(userDetails.getUsername()).orElseThrow();


        String access = jwtService.generateAccessToken(user);
        String refresh = UUID.randomUUID().toString();

        RefreshToken rt = new RefreshToken();
        rt.setToken(refresh);
        rt.setUser(user);
        rt.setExpiryDate(Instant.now().plusMillis(refreshMs));
        refreshRepo.save(rt);

        return ResponseEntity.ok(new AuthResponse(access, refresh));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody Map<String,String> body) {
        String refreshToken = body.get("refreshToken");
        refreshRepo.findByToken(refreshToken).ifPresent(refreshRepo::delete);
        return ResponseEntity.ok(Map.of("status","logged out"));
    }
}
