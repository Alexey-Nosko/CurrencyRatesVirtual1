package com.idf.currencyratesvirtual1.controller;

import com.idf.currencyratesvirtual1.service.RatesVirtualSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequiredArgsConstructor
public class RatesVirtualController {

    private final RatesVirtualSyncService ratesVirtualSyncService;

    @GetMapping("/sync-and-compare")
    public BigDecimal syncAndCompare(@RequestParam("code") String code) {
        return ratesVirtualSyncService.syncAndCompare(code);
    }
}
