package com.payment.wallet.web;


import com.payment.wallet.dto.BalanceDto;
import com.payment.wallet.dto.request.PaymentRequest;
import com.payment.wallet.dto.request.WalletRequest;
import com.payment.wallet.dto.response.WalletResponse;
import com.payment.wallet.entity.User;
import com.payment.wallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("api/v1/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final CurrentUserProvider userProvider;
    private final WalletService walletService;

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/create")
    public ResponseEntity<WalletResponse> create(@RequestBody WalletRequest walletRequest) {
        log.info("Received wallet creation request: {}", walletRequest);
        User user = userProvider.currentUser();
        WalletResponse walletResponse = walletService.create(user, walletRequest);
        log.info("Wallet created successfully for user {}: {}", user.getId(), walletResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(walletResponse);
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/balance")
    public ResponseEntity<BalanceDto> balance() {
        User user = userProvider.currentUser();
        BalanceDto balance = walletService.getBalance(user);
        log.info("Balance retrieved for user {}: {}", user.getId(), balance);
        return ResponseEntity.ok(balance);
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/credit")
    public ResponseEntity<String> credit(@Valid @RequestBody PaymentRequest creditRequest) {
        log.info("Credit request received: {}", creditRequest);
        User user = userProvider.currentUser();
        String credit = walletService.credit(user, creditRequest);
        log.info("Debit successful for user {}: {}", user.getId(), credit);
        return ResponseEntity.ok(credit);
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/debit")
    public ResponseEntity<String> debit(@Valid @RequestBody PaymentRequest creditRequest) {
        User user = userProvider.currentUser();
        String debit = walletService.debit(user, creditRequest);
        log.info("Debit successful for user {}: {}", user.getId(), debit);
        return ResponseEntity.ok(debit);
    }

}
