package com.example.demo.settlement;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.donation.LedgerEntryRepository;

@Service
public class SettlementVerificationService {

    private final LedgerEntryRepository ledgerEntryRepository;
    private final SettlementRepository settlementRepository;

    public SettlementVerificationService(LedgerEntryRepository ledgerEntryRepository,
                                         SettlementRepository settlementRepository) {
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.settlementRepository = settlementRepository;
    }

    public List<String> verify(YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
        List<String> errors = new ArrayList<>();

        for (Long creatorId : ledgerEntryRepository.findCreatorIdsRecordedBefore(end)) {
            Optional<Settlement> found = find(creatorId, month);
            if (found.isEmpty()) {
                errors.add(creatorId + "번: 정산 줄이 없음");
                continue;
            }
            Settlement settlement = found.get();
            long ledgerNet = ledgerEntryRepository.sumNetAmount(creatorId, start, end);
            long previousCarriedOut = find(creatorId, month.minusMonths(1))
                    .map(Settlement::getCarriedOut).orElse(0L);

            if (settlement.getNetAmount() != ledgerNet) {
                errors.add(creatorId + "번: 순수익이 원장과 다름 (원장 " + ledgerNet
                        + ", 정산 " + settlement.getNetAmount() + ")");
            }
            if (settlement.getCarriedIn() != previousCarriedOut) {
                errors.add(creatorId + "번: 이전 이월액이 지난달과 다름 (지난달 " + previousCarriedOut
                        + ", 정산 " + settlement.getCarriedIn() + ")");
            }
            if (!settlement.isBalanced()) {
                errors.add(creatorId + "번: 지급액과 다음 이월액의 합이 맞지 않음");
            }
        }
        return errors;
    }

    private Optional<Settlement> find(Long creatorId, YearMonth month) {
        return settlementRepository.findByCreatorIdAndSettlementMonth(creatorId, month.atDay(1));
    }
}
