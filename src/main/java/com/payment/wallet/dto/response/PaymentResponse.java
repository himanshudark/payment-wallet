package com.payment.wallet.dto.response;

import com.payment.wallet.constants.PaymentProvider;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public abstract class PaymentResponse {
    private String transactionId;
    private PaymentProvider mode;
    private BigDecimal amount;
    private String currency;
    private String status; // e.g., SUCCESS, FAILED, PENDING

    protected PaymentResponse(String transactionId, PaymentProvider mode, BigDecimal amount, String currency, String status) {
        this.transactionId = transactionId;
        this.mode = mode;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
    }

}
