package com.payment.wallet.validator;

import com.payment.wallet.entity.Wallet;
import com.payment.wallet.exception.BadRequestException;

import java.math.BigDecimal;

public class WalletValidatorUtil {

    private WalletValidatorUtil() {
    }

    public static void validateWalletForDebit(Wallet wallet, BigDecimal requiredAmount) {
        Validator<Wallet> walletValidator = TransactionValidator
                .isActiveWallet()
                .and(TransactionValidator.hasSufficientBalance(requiredAmount));

        Validator.ValidatorResponse result = walletValidator.apply(wallet);

        if (result != Validator.ValidatorResponse.SUCCESS) {
            throw new BadRequestException("Wallet validation failed: " + result);
        }
    }
}
