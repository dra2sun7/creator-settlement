package com.example.demo.settlement;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;
import java.time.YearMonth;

@Entity
public class Settlement {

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

    public Settlement(Long creatorId, YearMonth month, long carriedIn, long netAmount, long minPayout) {
        long total = carriedIn + netAmount;
        this.creatorId = creatorId;
        this.settlementMonth = month.atDay(1);
        this.carriedIn = carriedIn;
        this.netAmount = netAmount;
        this.payoutAmount = total >= minPayout ? total : 0;
        this.carriedOut = total - this.payoutAmount;
    }

    public long getCarriedOut() {
        return carriedOut;
    }

    public long getCarriedIn() {
        return carriedIn;
    }

    public long getNetAmount() {
        return netAmount;
    }

    public boolean isBalanced() {
        return carriedIn + netAmount == payoutAmount + carriedOut;
    }
}
