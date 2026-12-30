package io.github.fedorgit.tradingpairservice.dto;

import java.time.Instant;

public record TrendResponse (String symbol, Instant startDate, Instant endDate, PriceTrend trend) {
}
