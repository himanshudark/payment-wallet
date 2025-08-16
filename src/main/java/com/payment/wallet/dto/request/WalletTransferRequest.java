package com.payment.wallet.dto.request;

import com.payment.wallet.constants.PaymentProvider;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class WalletTransferRequest extends PaymentRequest {
    @NotBlank(message = "Bank account ID is required")
    private Long recipientUserId;

    public WalletTransferRequest(BigDecimal amount, String currency, Long recipientUserId) {
        super(PaymentProvider.WALLET, amount, currency);
        this.recipientUserId = recipientUserId;
    }


    @Override
    public void validate() {
        if (getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than 0.");
        }
    }

    public WalletTransferRequest() {
        super(PaymentProvider.WALLET, BigDecimal.ZERO, "INR");
    }

}
