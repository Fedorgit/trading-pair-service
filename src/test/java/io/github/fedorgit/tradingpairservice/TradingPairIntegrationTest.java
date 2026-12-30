package io.github.fedorgit.tradingpairservice;


import io.github.fedorgit.tradingpairservice.entity.TradingPairPriceEntity;
import io.github.fedorgit.tradingpairservice.repository.TradingPairPriceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.scheduler.enabled=false")
@AutoConfigureMockMvc
public class TradingPairIntegrationTest extends AbstractPostgresContainerTest {


    @Autowired
    private TradingPairPriceRepository repository;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void shouldGetRelevanceRecord() throws Exception {

        TradingPairPriceEntity entityOld = TradingPairPriceDataFactory.createPrice(
                BigDecimal.ONE,
                Instant.parse("2026-12-10T12:00:00Z")
        );

        TradingPairPriceEntity entityNew = TradingPairPriceDataFactory.createPrice(
                BigDecimal.ONE,
                Instant.parse("2026-12-10T12:01:00Z")
        );

        repository.save(entityOld);
        repository.save(entityNew);

        mockMvc.perform(get("/api/v1/prices/relevant"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fetchedAt").value("2026-12-10T12:01:00Z"))
                .andExpect(jsonPath("$.price").value(1));
    }

    @Test
    void shouldReturnNotFoundStatusForRelevant() throws Exception {
        mockMvc.perform(get("/api/v1/prices/relevant"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnRecordsInDatesRanges() throws Exception {

        TradingPairPriceEntity firstEntityOutRange = TradingPairPriceDataFactory.createPrice(
                BigDecimal.ZERO,
                Instant.parse("2026-11-01T12:00:00Z")
        );

        TradingPairPriceEntity firstEntityInRange = TradingPairPriceDataFactory.createPrice(
                new BigDecimal("6"),
                Instant.parse("2026-12-01T12:00:00Z")
        );

        TradingPairPriceEntity secondEntityInRange = TradingPairPriceDataFactory.createPrice(
                new BigDecimal("4"),
                Instant.parse("2026-12-10T12:01:00Z")
        );

        TradingPairPriceEntity secondEntityOutRange = TradingPairPriceDataFactory.createPrice(
                BigDecimal.ZERO,
                Instant.parse("2027-12-01T12:00:00Z")
        );

        repository.saveAll(List.of(firstEntityOutRange, firstEntityInRange, secondEntityOutRange, secondEntityInRange));

        mockMvc.perform(get("/api/v1/prices/average")
                        .param("from", "2026-12-01T12:00:00Z")
                        .param("to", "2026-12-10T12:01:00Z")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averagePrice").value("5.0"));

    }

    @Test
    void shouldReturnNotFoundStatusForAverage() throws Exception {
        mockMvc.perform(get("/api/v1/prices/average")
                        .param("from", "2026-12-01T12:00:00Z")
                        .param("to", "2026-12-10T12:01:00Z"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnBadRequestForAverageForMismatchDates() throws Exception {
        mockMvc.perform(get("/api/v1/prices/average")
                        .param("to", "2026-12-01T12:00:00Z")
                        .param("from", "2026-12-10T12:01:00Z"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnPagedPricesWhenRecordsExist() throws Exception {
        Instant t1 = Instant.parse("2026-12-10T10:00:00Z");
        Instant t2 = Instant.parse("2026-12-10T10:01:00Z");
        Instant t3 = Instant.parse("2026-12-10T10:02:00Z");

        repository.saveAll(List.of(
                TradingPairPriceDataFactory.createPrice(new BigDecimal("600.00"), t1),
                TradingPairPriceDataFactory.createPrice(new BigDecimal("605.00"), t2),
                TradingPairPriceDataFactory.createPrice(new BigDecimal("610.00"), t3)
        ));

        mockMvc.perform(get("/api/v1/prices")
                        .param("from", "2026-12-10T09:59:00Z")
                        .param("to", "2026-12-10T10:05:00Z")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].price").value(610.0))
                .andExpect(jsonPath("$.content[1].price").value(605.0))
                .andExpect(jsonPath("$.page.totalElements").value(3))
                .andExpect(jsonPath("$.page.totalPages").value(2))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.size").value(2));
    }

    @Test
    void shouldReturnEmptyPageWhenNoRecordsInRange() throws Exception {
        mockMvc.perform(get("/api/v1/prices")
                        .param("from", "2026-12-10T09:00:00Z")
                        .param("to", "2026-12-10T10:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.page.totalElements").value(0)); // добавили .page
    }

    @Test
    void shouldReturnBadRequestWhenFromDateIsAfterToDate() throws Exception {
        mockMvc.perform(get("/api/v1/prices")
                        .param("from", "2026-12-10T12:00:00Z")
                        .param("to", "2026-12-10T10:00:00Z"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnTrendWhenRecordsExistInRange() throws Exception {
        Instant t1 = Instant.parse("2026-12-10T10:00:00Z");
        Instant t2 = Instant.parse("2026-12-10T10:30:00Z");
        Instant t3 = Instant.parse("2026-12-10T11:00:00Z");

        repository.saveAll(List.of(
                TradingPairPriceDataFactory.createPrice(new BigDecimal("600.00"), t1),
                TradingPairPriceDataFactory.createPrice(new BigDecimal("580.00"), t2),
                TradingPairPriceDataFactory.createPrice(new BigDecimal("650.00"), t3)
        ));

        String from = "2026-12-10T10:00:00Z";
        String to = "2026-12-10T11:00:00Z";

        mockMvc.perform(get("/api/v1/prices/trend")
                        .param("from", from)
                        .param("to", to))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value("BNBUSDT"))
                .andExpect(jsonPath("$.startDate").value(from))
                .andExpect(jsonPath("$.endDate").value(to))
                .andExpect(jsonPath("$.trend").value("UPWARD"));
    }

    @Test
    void shouldThrowEntityNotFoundWhenNoRecordsInRangeForTrend() throws Exception {
        mockMvc.perform(get("/api/v1/prices/trend")
                        .param("from", "2026-12-10T10:00:00Z")
                        .param("to", "2026-12-10T11:00:00Z"))
                .andExpect(status().isNotFound());
    }


}
