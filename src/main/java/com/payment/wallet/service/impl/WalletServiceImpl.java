package com.payment.wallet.service.impl;


import com.payment.wallet.constants.TransactionType;
import com.payment.wallet.dto.BalanceDto;
import com.payment.wallet.dto.request.PaymentRequest;
import com.payment.wallet.dto.request.WalletRequest;
import com.payment.wallet.dto.response.PaymentResponse;
import com.payment.wallet.dto.response.WalletResponse;
import com.payment.wallet.entity.User;
import com.payment.wallet.entity.Wallet;
import com.payment.wallet.entity.WalletTransaction;
import com.payment.wallet.constants.PaymentProvider;
import com.payment.wallet.constants.TransactionStatus;
import com.payment.wallet.exception.BadRequestException;
import com.payment.wallet.strategy.GetPaymentServiceStrategy;
import com.payment.wallet.repository.WalletRepository;
import com.payment.wallet.repository.WalletTransactionRepo;
import com.payment.wallet.service.CreditService;
import com.payment.wallet.service.DebitService;
import com.payment.wallet.service.WalletService;
import com.payment.wallet.validator.WalletValidatorUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepo;
    private final WalletTransactionRepo txRepo;
    private final GetPaymentServiceStrategy getPaymentServiceStrategy;

    @Override
    public WalletResponse create(User user, WalletRequest walletRequest) {
        Optional<Wallet> walletOptional = walletRepo.findByUserId(user.getId());
        if(walletOptional.isPresent()) {
            throw new BadRequestException("Wallet already present for this user");
        }
        Wallet wallet = new Wallet();
        wallet.setBalance(walletRequest.getAmount());
        wallet.setCurrency(walletRequest.getCurrency());
        wallet.setUser(user);
        wallet.setActive(true);
        Wallet save = walletRepo.save(wallet);
        return WalletResponse.fromWallet(save);
    }

    @Override
    public BalanceDto getBalance(User user) {
        Wallet wallet = walletRepo.findByUserId(user.getId())
                .orElseThrow(() -> {
                    log.error("Wallet not found for user {}", user.getId());
                    return new BadRequestException("User not found");
                });
        return new BalanceDto(wallet.getBalance(), wallet.getCurrency());
    }

    @Override
    @Transactional
    public String credit(User user, PaymentRequest creditRequest) {
        log.info("Processing credit for user {} with request: {}", user.getId(), creditRequest);
        CreditService service = getPaymentServiceStrategy.getCreditService(creditRequest.getMode());
        PaymentResponse credit = service.credit(user, creditRequest);
        String ref = credit.getTransactionId();
        log.debug("Credit service returned transaction ID: {}", ref);
        doCredit(user, creditRequest, ref);
        log.info("Credit completed successfully for user {} with transaction ID {}", user.getId(), ref);
        return ref;
    }

    private void doCredit(User user, PaymentRequest creditRequest, String refKey) {
        BigDecimal amount = creditRequest.getAmount();
        if (amount == null || amount.signum() <= 0) {
            log.error("Invalid credit amount: {}", amount);
            throw new BadRequestException("amount must be positive");
        }

        Wallet wallet = getWallet(user);

        wallet.setBalance(wallet.getBalance().add(amount));
        saveCreditTransaction(refKey, wallet, amount);
        walletRepo.save(wallet);
        log.debug("Wallet balance updated for user {}:", user.getId());
    }

    private void saveCreditTransaction(String refKey, Wallet wallet, BigDecimal amount) {
        WalletTransaction tx = new WalletTransaction();
        tx.setWallet(wallet);
        tx.setAmount(amount);
        tx.setType(TransactionType.CREDIT);
        tx.setStatus(TransactionStatus.SUCCESS);
        tx.setReferenceKey(refKey);
        tx.setBalanceAfter(wallet.getBalance());
        txRepo.save(tx);
    }

    private Wallet getWallet(User user) {
        return walletRepo.findByUserIdForUpdate(user.getId())
                .orElseThrow(() -> {
                    log.error("Wallet not found for user {}", user.getId());
                    return new BadRequestException("User not found");
                });
    }

    @Override
    @Transactional
    public String debit(User user, PaymentRequest debitRequest) {
        Wallet wallet = walletRepo.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Wallet not found"));

        WalletValidatorUtil.validateWalletForDebit(wallet, debitRequest.getAmount());

        DebitService debitService = getPaymentServiceStrategy.getDebitService(debitRequest.getMode());
        PaymentResponse debit = debitService.debit(user, debitRequest);
        String ref = debit.getTransactionId();
        if (PaymentProvider.WALLET.equals(debitRequest.getMode())) {
            return ref;
        }
        doDebit(user, debitRequest, ref);
        return ref;
    }

    private void doDebit(User user, PaymentRequest creditRequest, String refKey) {
        BigDecimal amount = creditRequest.getAmount();
        if (amount == null || amount.signum() <= 0) {
            log.error("Invalid debit amount: {}", amount);
            throw new BadRequestException("amount must be positive");
        }
        Wallet wallet = getWallet(user);
        wallet.setBalance(wallet.getBalance().subtract(amount));
        saveDebitTransaction(refKey, wallet, amount);
        walletRepo.save(wallet);
        log.debug("Wallet balance updated for user {}: ", user.getId());
    }

    private void saveDebitTransaction(String refKey, Wallet wallet, BigDecimal amount) {
        WalletTransaction tx = new WalletTransaction();
        tx.setWallet(wallet);
        tx.setAmount(amount);
        tx.setType(TransactionType.DEBIT);
        tx.setStatus(TransactionStatus.SUCCESS);
        tx.setReferenceKey(refKey);
        tx.setBalanceAfter(wallet.getBalance());
        txRepo.save(tx);
    }
}
