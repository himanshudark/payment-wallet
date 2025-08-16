package com.payment.wallet.service.impl;

import com.payment.wallet.dto.request.PaymentRequest;
import com.payment.wallet.dto.response.PaymentResponse;
import com.payment.wallet.entity.User;
import com.payment.wallet.service.CreditService;
import org.springframework.stereotype.Service;

@Service
public class DebitCartPaymentService implements CreditService {
    @Override
    public PaymentResponse credit(User user, PaymentRequest request) {
        return null;
    }
}
