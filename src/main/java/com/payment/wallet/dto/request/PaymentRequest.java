package com.payment.wallet.dto.request;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.payment.wallet.constants.PaymentProvider;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "mode",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = BankPaymentRequest.class, name = "BANK"),
        @JsonSubTypes.Type(value = WalletTransferRequest.class, name = "WALLET"),
        @JsonSubTypes.Type(value = UPIPaymentRequest.class, name = "UPI")
})
@Data
public abstract class PaymentRequest {
    private PaymentProvider mode;
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;
    @NotBlank(message = "Currency is required")
    private String currency;

    protected PaymentRequest(PaymentProvider mode, BigDecimal amount, String currency) {
        this.mode = mode;
        this.amount = amount;
        this.currency = currency;
    }

    public abstract void validate();

}
