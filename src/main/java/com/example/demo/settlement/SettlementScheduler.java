package com.example.demo.settlement;

import java.time.YearMonth;
import java.time.ZoneId;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SettlementScheduler {

    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");

    private final SettlementService settlementService;

    public SettlementScheduler(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @Scheduled(cron = "0 0 4 1-3 * *", zone = "Asia/Seoul")
    public void settleLastMonth() {
        settlementService.settle(YearMonth.now(KOREA).minusMonths(1));
    }
}
