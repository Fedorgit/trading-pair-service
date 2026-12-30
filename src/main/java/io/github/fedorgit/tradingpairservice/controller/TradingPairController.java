package io.github.fedorgit.tradingpairservice.controller;

import io.github.fedorgit.tradingpairservice.dto.AveragePriceResponse;
import io.github.fedorgit.tradingpairservice.dto.TradingPairDto;
import io.github.fedorgit.tradingpairservice.service.TradingPairService;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Validated
public class TradingPairController {

    private final TradingPairService tradingPairService;

    @GetMapping("/prices/relevant")
    public TradingPairDto getRelevantPair() {
        return tradingPairService.getRelevantRecord();
    }

    @GetMapping("/prices/average")
    public AveragePriceResponse getAveragePrice(
            @RequestParam(name = "from")
            @PastOrPresent
            @NotNull
            Instant from,


            @RequestParam(name = "to")
            @PastOrPresent
            @NotNull
            Instant to
    )
    {
        return tradingPairService.getAveragePriceFromToDate(from,to);
    }

}
