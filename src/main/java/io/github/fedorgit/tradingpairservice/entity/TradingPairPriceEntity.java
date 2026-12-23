package io.github.fedorgit.tradingpairservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "trading_pair_prices")
public class TradingPairPriceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "symbol", nullable = false, length = 20)
    private String symbol;

    @Column(name = "price", nullable = false, precision = 19, scale = 8)
    private BigDecimal price;

    @Column(name = "mins", nullable = false)
    private Integer mins;

    @Column(name = "close_time", nullable = false)
    private Instant closeTime;

    @ColumnDefault("now()")
    @Column(name = "fetched_at", nullable = false)
    private Instant fetchedAt;

}