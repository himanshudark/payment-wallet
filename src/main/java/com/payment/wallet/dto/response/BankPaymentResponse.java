package com.payment.wallet.dto.response;

import com.payment.wallet.constants.PaymentProvider;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class BankPaymentResponse extends PaymentResponse {
    private String bankReferenceId;

    public BankPaymentResponse(String transactionId, BigDecimal amount, String currency, String status, String bankReferenceId) {
        super(transactionId, PaymentProvider.BANK, amount, currency, status);
        this.bankReferenceId = bankReferenceId;
    }


}
