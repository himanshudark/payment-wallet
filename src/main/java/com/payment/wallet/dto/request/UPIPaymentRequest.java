package com.payment.wallet.dto.request;

import com.payment.wallet.constants.PaymentProvider;
import com.payment.wallet.exception.BadRequestException;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Slf4j
@Getter
@Setter
public class UPIPaymentRequest extends PaymentRequest {
    @NotBlank(message = "Virtual Payment Address is required")
    private String vpa;

    public UPIPaymentRequest(BigDecimal amount, String currency, String vpa) {
        super(PaymentProvider.UPI, amount, currency);
        this.vpa = vpa;
    }

    public UPIPaymentRequest() {
        super(PaymentProvider.UPI, BigDecimal.ZERO, "INR");
    }

    @Override
    public void validate() {
        if (vpa == null || !vpa.contains("@")) {
            throw new BadRequestException("Valid UPI VPA is required.");
        }
    }
}
