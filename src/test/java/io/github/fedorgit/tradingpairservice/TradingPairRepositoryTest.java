package io.github.fedorgit.tradingpairservice;

import io.github.fedorgit.tradingpairservice.entity.TradingPairPriceEntity;
import io.github.fedorgit.tradingpairservice.repository.TradingPairPriceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class TradingPairRepositoryTest extends AbstractPostgresContainerTest {

    @Autowired
    private TradingPairPriceRepository repository;

    @BeforeEach
    void clearDB() {
        repository.deleteAll();
    }

    @Test
    void saveAndGetTradingPair() {
        TradingPairPriceEntity entity = new TradingPairPriceEntity();
        entity.setSymbol("BNBUSDT");
        entity.setFetchedAt(Instant.parse("2026-12-10T12:00:00Z"));
        entity.setPrice(BigDecimal.ONE);
        entity.setCloseTime(Instant.parse("2026-12-10T11:00:00Z"));
        entity.setMins(1);

        TradingPairPriceEntity saved = repository.save(entity);
        TradingPairPriceEntity found = repository.findById(saved.getId()).orElseThrow();

        assertAll(
                () -> assertNotNull(found.getId()),
                () -> assertEquals("BNBUSDT", found.getSymbol()),
                () -> assertEquals(0, BigDecimal.ONE.compareTo(found.getPrice())),
                () -> assertEquals(Instant.parse("2026-12-10T11:00:00Z"), found.getCloseTime()),
                () -> assertEquals(Instant.parse("2026-12-10T12:00:00Z"), found.getFetchedAt()),
                () -> assertEquals(1, found.getMins())
        );
    }


    @Test
    void shouldFindFirstByOrderByFetchedAtDesc() {
        TradingPairPriceEntity entityOld = new TradingPairPriceEntity();
        entityOld.setSymbol("BNBUSD");
        entityOld.setFetchedAt(Instant.parse("2026-12-10T12:00:00Z"));
        entityOld.setPrice(new BigDecimal(1));
        entityOld.setCloseTime(Instant.parse("2026-12-10T11:00:00Z"));
        entityOld.setMins(1);

        TradingPairPriceEntity entityNew = new TradingPairPriceEntity();
        entityNew.setSymbol("BNBUSD");
        entityNew.setFetchedAt(Instant.parse("2026-12-10T12:01:00Z"));
        entityNew.setPrice(new BigDecimal(1));
        entityNew.setCloseTime(Instant.parse("2026-12-10T11:50:00Z"));
        entityNew.setMins(1);

        repository.saveAll(List.of(entityOld, entityNew));

        TradingPairPriceEntity relevant = repository.findFirstByOrderByFetchedAtDesc()
                .orElseThrow();

        assertEquals(entityNew.getId(), relevant.getId());
    }


}
