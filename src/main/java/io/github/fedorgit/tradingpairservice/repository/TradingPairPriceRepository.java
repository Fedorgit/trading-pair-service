package io.github.fedorgit.tradingpairservice.repository;

import io.github.fedorgit.tradingpairservice.entity.TradingPairPriceEntity;
import io.github.fedorgit.tradingpairservice.repository.projection.PriceSymbolProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

public interface TradingPairPriceRepository extends JpaRepository<TradingPairPriceEntity, Long> {

    Optional<TradingPairPriceEntity> findFirstByOrderByFetchedAtDesc();

    @Query("""
            SELECT ROUND(AVG(p.price),8)
            FROM TradingPairPriceEntity p
            WHERE p.fetchedAt BETWEEN :from AND :to
            """)
    Optional<BigDecimal> findAveragePriceBetween(
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    Page<TradingPairPriceEntity> findAllByFetchedAtBetween(
            Instant from, Instant to, Pageable pageable
    );

    Optional<PriceSymbolProjection> findFirstByFetchedAtBetweenOrderByFetchedAtAsc(
            Instant from, Instant to
    );

    Optional<PriceSymbolProjection> findFirstByFetchedAtBetweenOrderByFetchedAtDesc(
            Instant from, Instant to
    );

    boolean existsBySymbolAndCloseTime(String symbol, Instant closeTime);

}
