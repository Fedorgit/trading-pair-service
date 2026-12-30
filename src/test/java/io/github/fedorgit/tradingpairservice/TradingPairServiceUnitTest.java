package io.github.fedorgit.tradingpairservice;


import io.github.fedorgit.tradingpairservice.dto.TradingPairDto;
import io.github.fedorgit.tradingpairservice.entity.TradingPairPriceEntity;
import io.github.fedorgit.tradingpairservice.mapper.TradingPairMapper;
import io.github.fedorgit.tradingpairservice.repository.TradingPairPriceRepository;
import io.github.fedorgit.tradingpairservice.service.TradingPairService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TradingPairServiceUnitTest {

    @Mock
    private TradingPairPriceRepository repository;

    @Mock
    private TradingPairMapper mapper;

    @InjectMocks
    private TradingPairService service;


    @Test
    void shouldThrowEntityNotFoundExceptionWhenRecordNotFound() {

        when(repository.findFirstByOrderByFetchedAtDesc())
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> service.getRelevantRecord());
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldReturnMappedDtoWhenRecordExists() {

        TradingPairPriceEntity entity = new TradingPairPriceEntity();

        TradingPairDto expectedDto = new TradingPairDto(
                "BNUSD",
                BigDecimal.ONE,
                Instant.parse("2026-12-10T12:01:00Z")
        );

        when(repository.findFirstByOrderByFetchedAtDesc())
                .thenReturn(Optional.of(entity));
        when(mapper.toDto(entity))
                .thenReturn(expectedDto);

        TradingPairDto actualDto = service.getRelevantRecord();

        assertEquals(expectedDto, actualDto);
        verify(mapper).toDto(entity);

    }

}
