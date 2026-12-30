package io.github.fedorgit.tradingpairservice.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TradingPairDto(String symbol, BigDecimal price, Instant fetchedAt) {
}