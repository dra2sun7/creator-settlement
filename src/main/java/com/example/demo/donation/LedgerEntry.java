package com.example.demo.donation;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

@Entity
public class LedgerEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String eventId;
    private Long creatorId;
    private long grossAmount;
    private long feeAmount;
    private long netAmount;
    private LocalDateTime recordedAt;

    protected LedgerEntry() {
    }

    public LedgerEntry(String eventId, Long creatorId, long grossAmount,
                       long feeAmount, LocalDateTime recordedAt) {
        this.eventId = eventId;
        this.creatorId = creatorId;
        this.grossAmount = grossAmount;
        this.feeAmount = feeAmount;
        this.netAmount = grossAmount - feeAmount;
        this.recordedAt = recordedAt;
    }

    public boolean hasSameContent(Long creatorId, long grossAmount) {
        return this.creatorId.equals(creatorId) && this.grossAmount == grossAmount;
    }
}
