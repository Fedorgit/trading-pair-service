package io.github.fedorgit.tradingpairservice.service;

import io.github.fedorgit.tradingpairservice.dto.TradingPairDto;
import io.github.fedorgit.tradingpairservice.mapper.TradingPairMapper;
import io.github.fedorgit.tradingpairservice.repository.TradingPairPriceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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

}
