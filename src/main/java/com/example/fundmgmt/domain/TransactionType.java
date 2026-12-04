package com.example.fundmgmt.domain;

import java.math.BigDecimal;

public enum TransactionType {
    CONTRIBUTION(1), INTEREST_INCOME(1),
    DISTRIBUTION(-1), GENERAL_EXPENSE(-1), MANAGEMENT_FEE(-1);

    private final int sign;

    TransactionType(int sign) { this.sign = sign; }

    /** Amounts are stored positive; the type decides whether they add to or reduce the balance.
     * Using BigDecimal for thread safety */

    public BigDecimal signed(BigDecimal amount) {
        return sign > 0 ? amount : amount.negate();
    }
}
