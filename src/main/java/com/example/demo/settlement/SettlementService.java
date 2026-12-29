package com.example.demo.settlement;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.donation.LedgerEntryRepository;

@Service
public class SettlementService {

    private static final long MIN_PAYOUT = 50_000;
    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");

    private final LedgerEntryRepository ledgerEntryRepository;
    private final SettlementRepository settlementRepository;

    public SettlementService(LedgerEntryRepository ledgerEntryRepository,
                             SettlementRepository settlementRepository) {
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.settlementRepository = settlementRepository;
    }

    public void settle(YearMonth month) {
        if (!month.isBefore(YearMonth.now(KOREA))) {
            throw new IllegalArgumentException("아직 끝나지 않은 달: " + month);
        }
        settleAll(month, MIN_PAYOUT);
    }

    public void settleFinal() {
        settleAll(YearMonth.now(KOREA), 0);
    }

    private void settleAll(YearMonth month, long minPayout) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
      
        for (Long creatorId : ledgerEntryRepository.findCreatorIdsRecordedBefore(start)) {
            if (find(creatorId, month.minusMonths(1)).isEmpty()) {
                throw new IllegalStateException("이전 달 정산이 끝나지 않은 크리에이터: " + creatorId);
            }
        }

        for (Long creatorId : ledgerEntryRepository.findCreatorIdsRecordedBefore(end)) {
            if (find(creatorId, month).isPresent()) {
                continue;
            }
            long carriedIn = find(creatorId, month.minusMonths(1))
                    .map(Settlement::getCarriedOut).orElse(0L);
            long netAmount = ledgerEntryRepository.sumNetAmount(creatorId, start, end);
            settlementRepository.save(new Settlement(creatorId, month, carriedIn, netAmount, minPayout));
        }
    }

    private Optional<Settlement> find(Long creatorId, YearMonth month) {
        return settlementRepository.findByCreatorIdAndSettlementMonth(creatorId, month.atDay(1));
    }
}
