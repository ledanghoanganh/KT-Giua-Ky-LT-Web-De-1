package vn.hcmute.finance24162006.dto;

import java.math.BigDecimal;

public class WalletSummary_24162006 {

    private Long walletId;
    private String walletName;
    private String walletType;
    private BigDecimal initialBalance;
    private BigDecimal currentBalance;

    public WalletSummary_24162006(Long walletId, String walletName, String walletType,
                                  BigDecimal initialBalance, BigDecimal currentBalance) {
        this.walletId = walletId;
        this.walletName = walletName;
        this.walletType = walletType;
        this.initialBalance = initialBalance;
        this.currentBalance = currentBalance;
    }

    public Long getWalletId() {
        return walletId;
    }

    public String getWalletName() {
        return walletName;
    }

    public String getWalletType() {
        return walletType;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }
}
