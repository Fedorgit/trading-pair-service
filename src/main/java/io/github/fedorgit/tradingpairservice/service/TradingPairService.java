package io.github.fedorgit.tradingpairservice.service;

import io.github.fedorgit.tradingpairservice.client.BinanceTradingPairPriceResponse;
import io.github.fedorgit.tradingpairservice.dto.AveragePriceResponse;
import io.github.fedorgit.tradingpairservice.dto.PriceTrend;
import io.github.fedorgit.tradingpairservice.dto.TradingPairDto;
import io.github.fedorgit.tradingpairservice.dto.TrendResponse;
import io.github.fedorgit.tradingpairservice.entity.TradingPairPriceEntity;
import io.github.fedorgit.tradingpairservice.exception.custom.DateValidationException;
import io.github.fedorgit.tradingpairservice.mapper.TradingPairMapper;
import io.github.fedorgit.tradingpairservice.repository.TradingPairPriceRepository;
import io.github.fedorgit.tradingpairservice.repository.projection.PriceSymbolProjection;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class TradingPairService {

    private final TradingPairPriceRepository tradingPairPriceRepository;
    private final TradingPairMapper tradingPairMapper;

    public TradingPairDto getRelevantRecord() {
        return tradingPairPriceRepository.findFirstByOrderByFetchedAtDesc()
                .map(tradingPairMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Latest trading pair price record not found"));
    }

    public AveragePriceResponse getAveragePriceFromToDate(Instant from, Instant to) {
        validateFromToDate(from, to);

        BigDecimal averagePrice = tradingPairPriceRepository.findAveragePriceBetween(from, to)
                .orElseThrow(() -> new EntityNotFoundException("No records in dates range"));

        return new AveragePriceResponse(averagePrice);
    }

    public Page<TradingPairDto> getTradingPairPricesPages(Instant from, Instant to, Pageable pageable) {
        validateFromToDate(from, to);

        return tradingPairPriceRepository.findAllByFetchedAtBetween(from, to, pageable)
                .map(tradingPairMapper::toDto);
    }

    @Transactional(readOnly = true)
    public TrendResponse getTrendFromToDate(Instant from, Instant to) {
        validateFromToDate(from, to);

        PriceSymbolProjection startPoint = tradingPairPriceRepository
                .findFirstByFetchedAtBetweenOrderByFetchedAtAsc(from, to)
                .orElseThrow(() -> new EntityNotFoundException("No records in dates range"));

        PriceSymbolProjection endPoint = tradingPairPriceRepository
                .findFirstByFetchedAtBetweenOrderByFetchedAtDesc(from, to)
                .orElseThrow(() -> new EntityNotFoundException("No records in dates range"));

        PriceTrend priceTrend = PriceTrend.fromPrices(startPoint.getPrice(), endPoint.getPrice());

        return new TrendResponse(endPoint.getSymbol(), from, to, priceTrend);
    }

    @Transactional
    public void saveFetchedPrice(String symbol, BinanceTradingPairPriceResponse response) {
        if (response == null || response.price() == null || response.closeTime() == null) {
            log.warn("Received incomplete response from Binance for symbol {}: {}", symbol, response);
            return;
        }

        Instant closeTime = Instant.ofEpochMilli(response.closeTime());
        if (tradingPairPriceRepository.existsBySymbolAndCloseTime(symbol, closeTime)) {
            log.debug("Price record for symbol {} and closeTime {} already exists, skipping", symbol, closeTime);
            return;
        }

        TradingPairPriceEntity entity = tradingPairMapper.toEntity(symbol, response, Instant.now());
        tradingPairPriceRepository.save(entity);
        log.info("Saved new price for {}: {} (closeTime: {})", symbol, response.price(), closeTime);
    }

    private void validateFromToDate(Instant from, Instant to) {
        if (to.isBefore(from)) {
            throw new DateValidationException("date from should be before to");
        }
    }

}
