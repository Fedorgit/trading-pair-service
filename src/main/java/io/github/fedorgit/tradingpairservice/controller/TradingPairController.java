package io.github.fedorgit.tradingpairservice.controller;

import io.github.fedorgit.tradingpairservice.dto.AveragePriceResponse;
import io.github.fedorgit.tradingpairservice.dto.TradingPairDto;
import io.github.fedorgit.tradingpairservice.dto.TrendResponse;
import io.github.fedorgit.tradingpairservice.service.TradingPairService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Validated
@Tag(name = "Trading Pair Prices", description = "Endpoints for retrieving latest price, history, average price, and trend")
public class TradingPairController {

    private final TradingPairService tradingPairService;

    @Operation(
            summary = "Get latest price record",
            description = "Returns the most recently fetched trading pair price record"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Latest record found"),
            @ApiResponse(responseCode = "404", description = "No price records found in database")
    })
    @GetMapping("/prices/relevant")
    public TradingPairDto getRelevantPair() {
        return tradingPairService.getRelevantRecord();
    }

    @Operation(
            summary = "Get average price for period",
            description = "Calculates the average price of the trading pair within the specified [from, to] UTC interval"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Average price calculated"),
            @ApiResponse(responseCode = "400", description = "Invalid date format or 'from' is after 'to'"),
            @ApiResponse(responseCode = "404", description = "No records found in the specified date range")
    })
    @GetMapping("/prices/average")
    public AveragePriceResponse getAveragePrice(
            @Parameter(description = "Start of the interval (ISO-8601 UTC)", example = "2026-12-30T00:00:00Z")
            @RequestParam(name = "from")
            @PastOrPresent
            @NotNull
            Instant from,

            @Parameter(description = "End of the interval (ISO-8601 UTC)", example = "2026-12-31T00:00:00Z")
            @RequestParam(name = "to")
            @PastOrPresent
            @NotNull
            Instant to
    ) {
        return tradingPairService.getAveragePriceFromToDate(from, to);
    }

    @Operation(
            summary = "Get paginated price history",
            description = "Returns a paginated list of price records within the [from, to] interval"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of price records retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid date range or pagination parameters")
    })
    @GetMapping("/prices")
    public PagedModel<TradingPairDto> getTradingPairPricesPages(
            @Parameter(description = "Start of the interval (ISO-8601 UTC)", example = "2026-12-30T00:00:00Z")
            @RequestParam(name = "from")
            @PastOrPresent
            @NotNull
            Instant from,

            @Parameter(description = "End of the interval (ISO-8601 UTC)", example = "2026-12-31T00:00:00Z")
            @RequestParam(name = "to")
            @PastOrPresent
            @NotNull
            Instant to,

            @ParameterObject
            @PageableDefault(size = 20, sort = "fetchedAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return new PagedModel<>(tradingPairService.getTradingPairPricesPages(from, to, pageable));
    }

    @Operation(
            summary = "Get price trend for period",
            description = "Determines the price trend (UPWARD, DOWNWARD, FLAT) by comparing boundary prices in [from, to]"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Price trend calculated"),
            @ApiResponse(responseCode = "400", description = "Invalid date format or 'from' is after 'to'"),
            @ApiResponse(responseCode = "404", description = "No records found in the specified date range")
    })
    @GetMapping("/prices/trend")
    public TrendResponse getTrend(
            @Parameter(description = "Start of the interval (ISO-8601 UTC)", example = "2026-12-30T00:00:00Z")
            @RequestParam(name = "from")
            @PastOrPresent
            @NotNull
            Instant from,

            @Parameter(description = "End of the interval (ISO-8601 UTC)", example = "2026-12-31T00:00:00Z")
            @RequestParam(name = "to")
            @PastOrPresent
            @NotNull
            Instant to
    ) {
        return tradingPairService.getTrendFromToDate(from, to);
    }
}
