package io.github.fedorgit.tradingpairservice.dto;

import java.math.BigDecimal;

public enum PriceTrend {
    FLAT, UPWARD, DOWNWARD;

    public static PriceTrend fromPrices(BigDecimal startPrice, BigDecimal endPrice) {
        int compared = endPrice.compareTo(startPrice);
        if (compared < 0) return DOWNWARD;
        if (compared > 0) return UPWARD;
        return FLAT;
    }
}
