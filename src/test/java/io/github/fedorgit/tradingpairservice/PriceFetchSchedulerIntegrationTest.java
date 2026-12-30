package io.github.fedorgit.tradingpairservice;

import io.github.fedorgit.tradingpairservice.client.BinanceClient;
import io.github.fedorgit.tradingpairservice.client.BinanceTradingPairPriceResponse;
import io.github.fedorgit.tradingpairservice.entity.TradingPairPriceEntity;
import io.github.fedorgit.tradingpairservice.repository.TradingPairPriceRepository;
import io.github.fedorgit.tradingpairservice.scheduler.PriceFetchScheduler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = {
        "app.scheduler.enabled=true",
        "app.binance.symbol=BNBUSDT",
        "app.binance.interval-poll=3600000"
})
@Testcontainers
class PriceFetchSchedulerIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    private PriceFetchScheduler scheduler;

    @Autowired
    private TradingPairPriceRepository repository;

    @MockitoBean
    private BinanceClient binanceClient;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void shouldFetchAndSaveNewPriceToDatabase() {
        long closeTimeMillis = 1735603200000L; // 2024-12-31T00:00:00Z
        BinanceTradingPairPriceResponse mockResponse = new BinanceTradingPairPriceResponse(
                5,
                new BigDecimal("615.42000000"),
                closeTimeMillis
        );
        when(binanceClient.getAveragePrice("BNBUSDT")).thenReturn(mockResponse);

        scheduler.fetchAndSavePrice();

        List<TradingPairPriceEntity> savedRecords = repository.findAll();
        assertEquals(1, savedRecords.size());

        TradingPairPriceEntity saved = savedRecords.getFirst();
        assertEquals("BNBUSDT", saved.getSymbol());
        assertEquals(0, new BigDecimal("615.42000000").compareTo(saved.getPrice()));
        assertEquals(5, saved.getMins());
        assertEquals(Instant.ofEpochMilli(closeTimeMillis), saved.getCloseTime());
        assertNotNull(saved.getFetchedAt());
    }

    @Test
    void shouldSkipDuplicateRecordWhenCloseTimeAlreadyExists() {
        long closeTimeMillis = 1735603200000L;
        BinanceTradingPairPriceResponse mockResponse = new BinanceTradingPairPriceResponse(
                5,
                new BigDecimal("615.42000000"),
                closeTimeMillis
        );
        when(binanceClient.getAveragePrice("BNBUSDT")).thenReturn(mockResponse);

        scheduler.fetchAndSavePrice();
        scheduler.fetchAndSavePrice();

         assertEquals(1, repository.count());
    }

    @Test
    void shouldNotCrashSchedulerWhenBinanceClientThrowsException() {
        when(binanceClient.getAveragePrice(anyString()))
                .thenThrow(new IllegalStateException("Binance API is unavailable"));

        assertDoesNotThrow(() -> scheduler.fetchAndSavePrice());
        assertEquals(0, repository.count());
    }
}
