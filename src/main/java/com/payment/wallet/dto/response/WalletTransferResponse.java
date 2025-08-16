package com.payment.wallet.dto.response;

import com.payment.wallet.constants.PaymentProvider;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class WalletTransferResponse extends PaymentResponse {
    private Long senderUserId;
    private Long recipientUserId;
    private String transferReferenceId;

    public WalletTransferResponse(
            String transactionId,
            BigDecimal amount,
            String currency,
            String status,
            Long senderUserId,
            Long recipientUserId
    ) {
        super(transactionId, PaymentProvider.WALLET, amount, currency, status);
        this.senderUserId = senderUserId;
        this.recipientUserId = recipientUserId;
    }

}
