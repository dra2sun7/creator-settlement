package com.example.demo.settlement;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;
import java.time.YearMonth;

@Entity
public class Settlement {

    private static final long MIN_PAYOUT = 50_000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long creatorId;
    private LocalDate settlementMonth;
    private long carriedIn;
    private long netAmount;
    private long payoutAmount;
    private long carriedOut;

    protected Settlement() {
    }

    public Settlement(Long creatorId, YearMonth month, long carriedIn, long netAmount) {
        long total = carriedIn + netAmount;
        this.creatorId = creatorId;
        this.settlementMonth = month.atDay(1);
        this.carriedIn = carriedIn;
        this.netAmount = netAmount;
        this.payoutAmount = total >= MIN_PAYOUT ? total : 0;
        this.carriedOut = total - this.payoutAmount;
    }

    public long getCarriedOut() {
        return carriedOut;
    }
}
