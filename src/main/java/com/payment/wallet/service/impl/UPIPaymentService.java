package com.payment.wallet.service.impl;


import com.payment.wallet.dto.request.PaymentRequest;
import com.payment.wallet.dto.request.UPIPaymentRequest;
import com.payment.wallet.dto.response.PaymentResponse;
import com.payment.wallet.dto.response.UPIPaymentResponse;
import com.payment.wallet.entity.User;
import com.payment.wallet.service.CreditService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class UPIPaymentService implements CreditService {

    @Override
    public PaymentResponse credit(User user, PaymentRequest request) {
        log.info("Starting UPI credit for user {} with request: {}", user.getId(), request);
        UPIPaymentRequest upiRequest = (UPIPaymentRequest) request;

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
