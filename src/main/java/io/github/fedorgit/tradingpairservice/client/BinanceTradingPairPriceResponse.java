package io.github.fedorgit.tradingpairservice.client;

import java.math.BigDecimal;

public record BinanceTradingPairPriceResponse (
        Integer mins,
        BigDecimal price,
        Long closeTime
) {
}
