package io.github.fedorgit.tradingpairservice.controller;

import io.github.fedorgit.tradingpairservice.dto.TradingPairDto;
import io.github.fedorgit.tradingpairservice.service.TradingPairService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TradingPairController {

    private final TradingPairService tradingPairService;

    @GetMapping("/prices/relevant")
    public TradingPairDto getRelevantPair() {
        return tradingPairService.getRelevantRecord();
    }

}
