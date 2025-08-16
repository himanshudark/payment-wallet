package com.payment.wallet.dto.response;

import com.payment.wallet.constants.PaymentProvider;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreditCardPaymentResponse extends PaymentResponse {
    private String authCode;

    public CreditCardPaymentResponse(String transactionId, BigDecimal amount, String currency, String status, String authCode) {
        super(transactionId, PaymentProvider.CREDIT_CARD, amount, currency, status);
        this.authCode = authCode;
    }

}
