package io.github.fedorgit.tradingpairservice.repostiroty;

import io.github.fedorgit.tradingpairservice.entity.TradingPairPriceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TradingPairPriceRepository extends JpaRepository<TradingPairPriceEntity, Long> {

    Optional<TradingPairPriceEntity> findFirstByOrderByFetchedAtDesc();

    @Query("""
                    SELECT AVG(p.price)
                    from TradingPairPriceEntity p
                    WHERE p.fetchedAt BETWEEN :from AND :to
            """)
    Optional<TradingPairPriceEntity> findAveragePriceBetween(
            @Param("from") Instant from, @Param("to") Instant to
    );

    Page<TradingPairPriceEntity> findAllByFetchedAtBetween(
            Instant from, Instant to, Pageable pageable
    );

    List<TradingPairPriceEntity> findAllByFetchedAtBetweenOrderByFetchedAtAsc(
            Instant from, Instant to
    );

}
