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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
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

        TradingPairPriceEntity entityOld = new TradingPairPriceEntity();
        entityOld.setSymbol("BNUSD");
        entityOld.setFetchedAt(Instant.parse("2026-12-10T12:00:00Z"));
        entityOld.setPrice(new BigDecimal(1));
        entityOld.setCloseTime(Instant.parse("2026-12-10T11:00:00Z"));
        entityOld.setMins(1);

        TradingPairPriceEntity entityNew = new TradingPairPriceEntity();
        entityNew.setSymbol("BNUSD");
        entityNew.setFetchedAt(Instant.parse("2026-12-10T12:01:00Z"));
        entityNew.setPrice(new BigDecimal(2));
        entityNew.setCloseTime(Instant.parse("2026-12-10T11:50:00Z"));
        entityNew.setMins(1);

        repository.save(entityOld);
        repository.save(entityNew);

        mockMvc.perform(get("/api/v1/prices/relevant"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fetchedAt").value("2026-12-10T12:01:00Z"))
                .andExpect(jsonPath("$.price").value(2));
    }

    @Test
    void shouldReturnNotFoundStatus() throws Exception {
        mockMvc.perform(get("/api/v1/prices/relevant"))
                .andExpect(status().isNotFound());
    }


}
