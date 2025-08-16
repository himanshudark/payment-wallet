package com.payment.wallet.service;


import com.payment.wallet.dto.BalanceDto;
import com.payment.wallet.dto.request.PaymentRequest;
import com.payment.wallet.dto.request.WalletRequest;
import com.payment.wallet.dto.response.WalletResponse;
import com.payment.wallet.entity.User;

public interface WalletService {

    WalletResponse create(User user, WalletRequest walletRequest);

    BalanceDto getBalance(User user);

    String credit(User user, PaymentRequest creditRequest);

    String debit(User user, PaymentRequest creditRequest);
}
