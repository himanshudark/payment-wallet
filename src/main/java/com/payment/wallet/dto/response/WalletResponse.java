package com.payment.wallet.dto.response;

import com.payment.wallet.entity.Wallet;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletResponse {
    private Long id;
    private BigDecimal amount;
    private String currency;
    private boolean active;

    public static WalletResponse fromWallet(Wallet wallet) {
        WalletResponse walletResponse = new WalletResponse();
        walletResponse.setId(wallet.getId());
        walletResponse.setAmount(wallet.getBalance());
        walletResponse.setCurrency(wallet.getCurrency());
        walletResponse.setActive(wallet.isActive());
        return walletResponse;
    }
}
