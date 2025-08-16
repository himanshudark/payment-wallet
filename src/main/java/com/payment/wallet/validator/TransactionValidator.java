package com.payment.wallet.validator;


import com.payment.wallet.entity.Wallet;

import java.math.BigDecimal;
import java.util.Optional;

public class TransactionValidator {
    private TransactionValidator() {
    }

    public static Validator<Wallet> isActiveWallet() {
        return wallet -> Optional.ofNullable(wallet)
                .filter(Wallet::isActive)
                .map(w -> Validator.ValidatorResponse.SUCCESS)
                .orElse(Validator.ValidatorResponse.INACTIVE_ACCOUNT);

    }

    public static Validator<Wallet> hasSufficientBalance(BigDecimal requiredAmount) {
        return wallet -> {
            if (wallet == null || wallet.getBalance() == null || requiredAmount == null) {
                return Validator.ValidatorResponse.INVALID_AMOUNT;
            }
            return wallet.getBalance().compareTo(requiredAmount) >= 0
                    ? Validator.ValidatorResponse.SUCCESS
                    : Validator.ValidatorResponse.INSUFFICIENT_BALANCE;
        };
    }


}
