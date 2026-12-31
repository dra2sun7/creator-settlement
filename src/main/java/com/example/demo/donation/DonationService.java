package com.example.demo.donation;

import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DonationService {

    private static final long FEE_PERCENT = 10;
    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");

    private final LedgerEntryRepository ledgerEntryRepository;

    public DonationService(LedgerEntryRepository ledgerEntryRepository) {
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    public boolean recordDonation(DonationRequest request) {
        if (request.amount() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "후원 금액은 1원 이상이어야 함");
        }
        long fee = calculateFee(request.amount());
        LedgerEntry entry = new LedgerEntry(
                request.eventId(), request.creatorId(), request.amount(),
                fee, LocalDateTime.now(KOREA));
        try {
            ledgerEntryRepository.save(entry);
            return true;
        } catch (DataIntegrityViolationException e) {
            LedgerEntry existing = ledgerEntryRepository.findByEventId(request.eventId())
                    .orElseThrow(() -> e);
            if (!existing.hasSameContent(request.creatorId(), request.amount())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "이벤트 ID는 같지만 내용이 다른 후원");
            }
            return false;
        }
    }

    static long calculateFee(long amount) {
        return amount * FEE_PERCENT / 100;
    }
}
