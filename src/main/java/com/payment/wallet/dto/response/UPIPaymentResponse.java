package com.payment.wallet.dto.response;

import com.payment.wallet.constants.PaymentProvider;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UPIPaymentResponse extends PaymentResponse {
    private String upiTransactionId;

    public UPIPaymentResponse(String transactionId, BigDecimal amount, String currency, String status, String upiTransactionId) {
        super(transactionId, PaymentProvider.UPI, amount, currency, status);
        this.upiTransactionId = upiTransactionId;
    }

}
