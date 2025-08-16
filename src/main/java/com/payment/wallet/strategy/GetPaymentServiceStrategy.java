package com.payment.wallet.strategy;

import com.payment.wallet.constants.PaymentProvider;
import com.payment.wallet.exception.BadRequestException;
import com.payment.wallet.service.CreditService;
import com.payment.wallet.service.DebitService;
import com.payment.wallet.service.impl.CreditCardPaymentService;
import com.payment.wallet.service.impl.DebitCartPaymentService;
import com.payment.wallet.service.impl.UPIDebitService;
import com.payment.wallet.service.impl.UPIPaymentService;
import com.payment.wallet.service.impl.WalletDebitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetPaymentServiceStrategy {

    private final UPIPaymentService upiPaymentService;
    private final CreditCardPaymentService creditCardPaymentService;
    private final DebitCartPaymentService debitCartPaymentService;

    private final UPIDebitService upiDebitService;
    private final WalletDebitService walletDebitService;

    public CreditService getCreditService(PaymentProvider provider) {
        return switch (provider) {
            case UPI -> upiPaymentService;
            case CREDIT_CARD -> creditCardPaymentService;
            case DEBIT_CARD -> debitCartPaymentService;
            default -> throw new BadRequestException("Unsupported credit payment provider: " + provider);
        };
    }

    public DebitService getDebitService(PaymentProvider provider) {
        return switch (provider) {
            case UPI -> upiDebitService;
            case WALLET -> walletDebitService;
            default -> throw new BadRequestException("Unsupported debit payment provider: " + provider);
        };
    }
}




