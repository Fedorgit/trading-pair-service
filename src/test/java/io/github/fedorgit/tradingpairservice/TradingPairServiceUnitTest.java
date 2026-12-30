package io.github.fedorgit.tradingpairservice;


import io.github.fedorgit.tradingpairservice.dto.PriceTrend;
import io.github.fedorgit.tradingpairservice.dto.TradingPairDto;
import io.github.fedorgit.tradingpairservice.entity.TradingPairPriceEntity;
import io.github.fedorgit.tradingpairservice.mapper.TradingPairMapper;
import io.github.fedorgit.tradingpairservice.repository.TradingPairPriceRepository;
import io.github.fedorgit.tradingpairservice.service.TradingPairService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @Test
    void shouldReturnMappedPageWhenRecordsExist() {
        Instant from = Instant.parse("2026-12-10T10:00:00Z");
        Instant to = Instant.parse("2026-12-10T11:00:00Z");
        Pageable pageable = PageRequest.of(0, 10);

        TradingPairPriceEntity entity = TradingPairPriceDataFactory.createPrice(
                BigDecimal.ONE,
                Instant.parse("2026-12-10T10:30:00Z")
        );
        TradingPairDto expectedDto = new TradingPairDto(
                "BNBUSDT",
                BigDecimal.ONE,
                Instant.parse("2026-12-10T10:30:00Z")
        );

        Page<TradingPairPriceEntity> entityPage = new PageImpl<>(List.of(entity), pageable, 1);

        when(repository.findAllByFetchedAtBetween(from, to, pageable))
                .thenReturn(entityPage);
        when(mapper.toDto(entity))
                .thenReturn(expectedDto);

        Page<TradingPairDto> actualPage = service.getTradingPairPricesPages(from, to, pageable);

        assertEquals(1, actualPage.getTotalElements());
        assertEquals(expectedDto, actualPage.getContent().getFirst());
        verify(mapper).toDto(entity);
    }

    @ParameterizedTest
    @CsvSource({
            "600.00, 650.00, UPWARD",
            "650.00, 600.00, DOWNWARD",
            "600.00, 600.00, FLAT",
            "600.0,  600.00, FLAT"
    })
    void shouldCalculateCorrectTrendFromPrices(BigDecimal startPrice, BigDecimal endPrice, PriceTrend expectedTrend) {
        PriceTrend actualTrend = PriceTrend.fromPrices(startPrice, endPrice);

        assertEquals(expectedTrend, actualTrend);
    }

}
