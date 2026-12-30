package io.github.fedorgit.tradingpairservice;

import io.github.fedorgit.tradingpairservice.client.BinanceClient;
import io.github.fedorgit.tradingpairservice.client.BinanceTradingPairPriceResponse;
import io.github.fedorgit.tradingpairservice.config.RestClientConfig;
import io.github.fedorgit.tradingpairservice.config.SchedulingRetryConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.ExpectedCount.times;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(BinanceClient.class)
@Import({RestClientConfig.class, SchedulingRetryConfig.class})
@TestPropertySource(properties = {
        "app.binance.base-url=http://localhost",
        "app.binance.retry.delay=10"
})
class BinanceClientTest {

    @Autowired
    private BinanceClient binanceClient;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void shouldReturnAveragePriceWhenBinanceRespondsSuccessfully() {
        String jsonResponse = """
                {
                  "mins": 5,
                  "price": "615.42000000",
                  "closeTime": 1735603200000
                }
                """;

        server.expect(requestTo("http://localhost/api/v3/avgPrice?symbol=BNBUSDT"))
                .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));

        BinanceTradingPairPriceResponse response = binanceClient.getAveragePrice("BNBUSDT");

        assertEquals(5, response.mins());
        assertEquals(new BigDecimal("615.42000000"), response.price());
        assertEquals(1735603200000L, response.closeTime());
        server.verify();
    }

    @Test
    void shouldRetryThreeTimesAndCallRecoverWhenServerReturns5xx() {
        server.expect(times(3), requestTo("http://localhost/api/v3/avgPrice?symbol=BNBUSDT"))
                .andRespond(withServerError());

        assertThrows(IllegalStateException.class, () -> binanceClient.getAveragePrice("BNBUSDT"));
        server.verify();
    }
}

