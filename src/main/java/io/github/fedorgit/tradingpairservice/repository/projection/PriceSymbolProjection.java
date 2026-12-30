package io.github.fedorgit.tradingpairservice.repository.projection;

import java.math.BigDecimal;

public interface PriceSymbolProjection {
    String getSymbol();

    BigDecimal getPrice();
}
