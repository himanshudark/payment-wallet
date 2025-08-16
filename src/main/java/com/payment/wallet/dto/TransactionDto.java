package com.payment.wallet.dto;

import com.payment.wallet.constants.TransactionStatus;
import com.payment.wallet.constants.TransactionType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class TransactionDto {
    private Long id;
    private BigDecimal amount;
    private TransactionType type;
    private TransactionStatus status;
    private BigDecimal balanceAfter;
    private String referenceKey;
    private String memo;
    private Instant createdAt;
}