package com.payment.wallet.dto.request;

import com.payment.wallet.constants.PaymentProvider;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreditCardPaymentRequest extends PaymentRequest {
    private String cardNumber;
    private String expiry;
    private String cvv;

    public CreditCardPaymentRequest(BigDecimal amount, String currency, String cardNumber, String expiry, String cvv) {
        super(PaymentProvider.CREDIT_CARD, amount, currency);
        this.cardNumber = cardNumber;
        this.expiry = expiry;
        this.cvv = cvv;
    }


    @Override
    public void validate() {
        if (cardNumber == null || cvv == null || expiry == null) {
            throw new IllegalArgumentException("Card details are incomplete.");
        }
    }
}
