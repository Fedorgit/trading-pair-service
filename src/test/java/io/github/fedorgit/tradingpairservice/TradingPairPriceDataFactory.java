package io.github.fedorgit.tradingpairservice;

import io.github.fedorgit.tradingpairservice.entity.TradingPairPriceEntity;

import java.math.BigDecimal;
import java.time.Instant;

public class TradingPairPriceDataFactory {

    private TradingPairPriceDataFactory() {
    }

    public static TradingPairPriceEntity createPrice(BigDecimal price, Instant fetchedAt) {
        return createPrice("BNBUSDT", price, fetchedAt);
    }

    public static TradingPairPriceEntity createPrice(String symbol, BigDecimal price, Instant fetchedAt) {
        TradingPairPriceEntity entity = new TradingPairPriceEntity();
        entity.setSymbol(symbol);
        entity.setPrice(price);
        entity.setFetchedAt(fetchedAt);

        entity.setCloseTime(fetchedAt.minusSeconds(60));
        entity.setMins(1);
        return entity;
    }


}
