package com.payment.wallet.service.impl;


import com.payment.wallet.dto.request.PaymentRequest;
import com.payment.wallet.dto.request.UPIPaymentRequest;
import com.payment.wallet.dto.response.PaymentResponse;
import com.payment.wallet.dto.response.UPIPaymentResponse;
import com.payment.wallet.entity.User;
import com.payment.wallet.service.DebitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class UPIDebitService implements DebitService {

    @Override
    public PaymentResponse debit(User user, PaymentRequest creditRequest) {
        log.info("Starting UPI debit for user {} with request: {}", user.getId(), creditRequest);
        UPIPaymentRequest upiRequest = (UPIPaymentRequest) creditRequest;

        upiRequest.validate();

        String transactionId = UUID.randomUUID().toString();
        String upiTransactionId = "UPI-TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        log.info("Generated transaction IDs for user {}: transactionId={}, upiTransactionId={}",
                user.getId(), transactionId, upiTransactionId);

        return new UPIPaymentResponse(
                transactionId,
                upiRequest.getAmount(),
                upiRequest.getCurrency(),
                "SUCCESS",
                upiTransactionId
        );
    }
}
