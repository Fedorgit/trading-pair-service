package io.github.fedorgit.tradingpairservice.scheduler;

import io.github.fedorgit.tradingpairservice.client.BinanceClient;
import io.github.fedorgit.tradingpairservice.client.BinanceTradingPairPriceResponse;
import io.github.fedorgit.tradingpairservice.service.TradingPairService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(value = "app.scheduler.enabled", havingValue = "true", matchIfMissing = true)
public class PriceFetchScheduler {

    private final BinanceClient binanceClient;
    private final TradingPairService tradingPairService;

    @Value("${app.binance.symbol}")
    private String symbol;

    @Scheduled(fixedRateString = "${app.binance.interval-poll}")
    public void fetchAndSavePrice() {
        try {
            BinanceTradingPairPriceResponse response = binanceClient.getAveragePrice(symbol);
            tradingPairService.saveFetchedPrice(symbol, response);
        } catch (Exception ex) {
            log.error("Scheduled price fetch failed for symbol {}", symbol, ex);
        }
    }
}
