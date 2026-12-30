package io.github.fedorgit.tradingpairservice.mapper;

import io.github.fedorgit.tradingpairservice.client.BinanceTradingPairPriceResponse;
import io.github.fedorgit.tradingpairservice.dto.TradingPairDto;
import io.github.fedorgit.tradingpairservice.entity.TradingPairPriceEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.time.Instant;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TradingPairMapper {

    TradingPairDto toDto(TradingPairPriceEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "symbol", source = "symbol")
    @Mapping(target = "price", source = "response.price")
    @Mapping(target = "mins", source = "response.mins")
    @Mapping(target = "closeTime", expression = "java(java.time.Instant.ofEpochMilli(response.closeTime()))")
    @Mapping(target = "fetchedAt", source = "fetchedAt")
    TradingPairPriceEntity toEntity(String symbol, BinanceTradingPairPriceResponse response, Instant fetchedAt);

}
