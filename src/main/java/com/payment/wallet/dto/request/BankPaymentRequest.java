package com.payment.wallet.dto.request;


import com.payment.wallet.constants.PaymentProvider;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class BankPaymentRequest extends PaymentRequest {

    @NotBlank(message = "Bank account ID is required")
    private String bankAccountId;

    public BankPaymentRequest(BigDecimal amount, String currency, String bankAccountId) {
        super(PaymentProvider.BANK, amount, currency);
        this.bankAccountId = bankAccountId;
    }

    @Override
    public void validate() {
        if (bankAccountId == null || bankAccountId.isEmpty()) {
            throw new IllegalArgumentException("Bank account ID is required.");
        }
    }
}
