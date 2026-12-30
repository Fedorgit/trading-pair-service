package io.github.fedorgit.tradingpairservice.service;

import io.github.fedorgit.tradingpairservice.dto.AveragePriceResponse;
import io.github.fedorgit.tradingpairservice.dto.TradingPairDto;
import io.github.fedorgit.tradingpairservice.exception.custom.DateValidationException;
import io.github.fedorgit.tradingpairservice.mapper.TradingPairMapper;
import io.github.fedorgit.tradingpairservice.repository.TradingPairPriceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TradingPairService {

    private final TradingPairPriceRepository tradingPairPriceRepository;
    private final TradingPairMapper tradingPairMapper;

    public TradingPairDto getRelevantRecord() {
        return tradingPairPriceRepository.findFirstByOrderByFetchedAtDesc()
                .map(tradingPairMapper::toDto)
                .orElseThrow(()->new EntityNotFoundException("Latest trading pair price record not found"));
    }

    public AveragePriceResponse getAveragePriceFromToDate(Instant from, Instant to){
        if (to.isBefore(from)) {
            throw new DateValidationException("date from should be before to");
        }

        BigDecimal averagePrice = tradingPairPriceRepository.findAveragePriceBetween(from, to)
                .orElseThrow(()->new EntityNotFoundException("No records in dates range"));

        return new AveragePriceResponse(averagePrice);
    }

}
