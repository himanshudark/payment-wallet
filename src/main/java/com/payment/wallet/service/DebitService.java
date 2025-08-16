package com.payment.wallet.service;


import com.payment.wallet.dto.request.PaymentRequest;
import com.payment.wallet.dto.response.PaymentResponse;
import com.payment.wallet.entity.User;

public interface DebitService {

    PaymentResponse debit(User user, PaymentRequest creditRequest);

}
