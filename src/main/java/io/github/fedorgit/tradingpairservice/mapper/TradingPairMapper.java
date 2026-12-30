package io.github.fedorgit.tradingpairservice.mapper;

import io.github.fedorgit.tradingpairservice.dto.TradingPairDto;
import io.github.fedorgit.tradingpairservice.entity.TradingPairPriceEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TradingPairMapper {

    TradingPairDto toDto(TradingPairPriceEntity entity);
}
