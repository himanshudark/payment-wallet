package com.payment.wallet.service.impl;


import com.payment.wallet.constants.TransactionType;
import com.payment.wallet.dto.request.PaymentRequest;
import com.payment.wallet.dto.request.WalletTransferRequest;
import com.payment.wallet.dto.response.PaymentResponse;
import com.payment.wallet.dto.response.WalletTransferResponse;
import com.payment.wallet.entity.User;
import com.payment.wallet.entity.Wallet;
import com.payment.wallet.entity.WalletTransaction;
import com.payment.wallet.constants.TransactionStatus;
import com.payment.wallet.exception.BadRequestException;
import com.payment.wallet.repository.WalletRepository;
import com.payment.wallet.repository.WalletTransactionRepo;
import com.payment.wallet.service.DebitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WalletDebitService implements DebitService {

    private final WalletRepository walletRepo;
    private final WalletTransactionRepo txRepo;

    @Override
    public PaymentResponse debit(User user, PaymentRequest creditRequest) {
        log.info("Starting wallet debit for user {} with request: {}", user.getId(), creditRequest);

        WalletTransferRequest transferRequest = (WalletTransferRequest) creditRequest;

        validateRequest(user, transferRequest);

        String refKey = UUID.randomUUID().toString();
        Wallet fromWallet = getWalletOrThrow(user.getId());
        Wallet toWallet = getWalletOrThrow(transferRequest.getRecipientUserId());

        validateTransfer(fromWallet, toWallet, transferRequest.getAmount());

        processDebit(fromWallet, transferRequest.getAmount(), refKey);
        processCredit(toWallet, transferRequest.getAmount(), refKey);

        return buildResponse(refKey, transferRequest, user.getId());
    }

    private void validateRequest(User user, WalletTransferRequest transferRequest) {
        if (user.getId().equals(transferRequest.getRecipientUserId())) {
            log.error("Receiver and sender are the same user: {}", user.getId());
            throw new BadRequestException("Receiver and Sender cannot be the same");
        }
    }

    private Wallet getWalletOrThrow(Long userId) {
        return walletRepo.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Wallet not found for user " + userId));
    }

    private void validateTransfer(Wallet from, Wallet to, BigDecimal amount) {
        if (from.getId().equals(to.getId())) {
            throw new BadRequestException("Cannot transfer to self");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new BadRequestException("Amount must be positive");
        }
        if (from.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient balance");
        }
    }

    private void processDebit(Wallet fromWallet, BigDecimal amount, String refKey) {
        fromWallet.setBalance(fromWallet.getBalance().subtract(amount));
        WalletTransaction debitTx = new WalletTransaction();
        debitTx.setWallet(fromWallet);
        debitTx.setAmount(amount);
        debitTx.setType(TransactionType.DEBIT);
        debitTx.setStatus(TransactionStatus.SUCCESS);
        debitTx.setReferenceKey(refKey);
        debitTx.setBalanceAfter(fromWallet.getBalance());
        txRepo.save(debitTx);
        log.info("Debited {} from wallet of user {}. New balance: {}", amount, fromWallet.getUser().getId(), fromWallet.getBalance());
    }

    private void processCredit(Wallet toWallet, BigDecimal amount, String refKey) {
        toWallet.setBalance(toWallet.getBalance().add(amount));
        WalletTransaction creditTx = new WalletTransaction();
        creditTx.setWallet(toWallet);
        creditTx.setAmount(amount);
        creditTx.setType(TransactionType.CREDIT);
        creditTx.setStatus(TransactionStatus.SUCCESS);
        creditTx.setReferenceKey(refKey);
        creditTx.setBalanceAfter(toWallet.getBalance());
        txRepo.save(creditTx);
        log.info("Credited {} to wallet of user {}. New balance: {}", amount, toWallet.getUser().getId(), toWallet.getBalance());
    }

    private WalletTransferResponse buildResponse(String refKey, WalletTransferRequest transferRequest, Long senderUserId) {
        return new WalletTransferResponse(
                refKey,
                transferRequest.getAmount(),
                transferRequest.getCurrency(),
                "SUCCESS",
                senderUserId,
                transferRequest.getRecipientUserId()
        );
    }
}
