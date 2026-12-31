package io.github.fedorgit.tradingpairservice.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class BinanceClient {

    private final RestClient binanceRestClient;

    @Value("${app.binance.avg-price-path:/api/v3/avgPrice}")
    private String avgPricePath;

    @Retryable(
            retryFor = {ResourceAccessException.class, HttpServerErrorException.class},
            maxAttemptsExpression = "${app.binance.retry.max-attempts:3}",
            backoff = @Backoff(
                    delayExpression = "${app.binance.retry.delay:1000}",
                    multiplierExpression = "${app.binance.retry.multiplier:2.0}"
            )
    )
    public BinanceTradingPairPriceResponse getAveragePrice(String symbol) {
        log.debug("Fetching average price from Binance for symbol: {}", symbol);

        return binanceRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(avgPricePath)
                        .queryParam("symbol", symbol)
                        .build())
                .retrieve()
                .body(BinanceTradingPairPriceResponse.class);
    }

    @Recover
    public BinanceTradingPairPriceResponse recover(ResourceAccessException ex, String symbol) {
        log.error("Network error while fetching price from Binance for symbol {} after all retry attempts", symbol, ex);
        throw new IllegalStateException("Binance API is unavailable for symbol: " + symbol, ex);
    }

    @Recover
    public BinanceTradingPairPriceResponse recover(HttpServerErrorException ex, String symbol) {
        log.error("Binance server error ({}) for symbol {} after all retry attempts", ex.getStatusCode(), symbol, ex);
        throw new IllegalStateException("Binance API is unavailable for symbol: " + symbol, ex);
    }

    @Recover
    public BinanceTradingPairPriceResponse recover(HttpClientErrorException ex, String symbol) {
        log.error("Client error ({}) while fetching price from Binance for symbol {}: {}",
                ex.getStatusCode(), symbol, ex.getResponseBodyAsString());
        throw new IllegalArgumentException("Invalid request to Binance API for symbol: " + symbol, ex);
    }


}
