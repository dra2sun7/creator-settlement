package com.example.demo.donation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class DonationServiceTest {

    private final LedgerEntryRepository repository = mock(LedgerEntryRepository.class);
    private final DonationService service = new DonationService(repository);

    @Test
    void 수수료의_1원_미만은_버린다() {
        long fee = DonationService.calculateFee(999);

        assertThat(fee).isEqualTo(99);
    }

    @Test
    void 이벤트_ID와_내용이_모두_같으면_중복으로_처리한다() {
        이미_기록된_후원("evt-2", 7L, 1500);

        boolean recorded = service.recordDonation(new DonationRequest("evt-2", 7L, 1500));

        assertThat(recorded).isFalse();
    }

    @Test
    void 이벤트_ID는_같고_금액이_다르면_409로_거절한다() {
        이미_기록된_후원("evt-2", 7L, 1500);

        assertConflict(new DonationRequest("evt-2", 7L, 2000));
    }

    @Test
    void 이벤트_ID는_같고_크리에이터가_다르면_409로_거절한다() {
        이미_기록된_후원("evt-2", 7L, 1500);

        assertConflict(new DonationRequest("evt-2", 8L, 1500));
    }

    private void 이미_기록된_후원(String eventId, Long creatorId, long amount) {
        LedgerEntry existing = new LedgerEntry(eventId, creatorId, amount,
                DonationService.calculateFee(amount), LocalDateTime.now());
        when(repository.save(any())).thenThrow(new DataIntegrityViolationException("중복"));
        when(repository.findByEventId(eventId)).thenReturn(Optional.of(existing));
    }

    private void assertConflict(DonationRequest request) {
        assertThatThrownBy(() -> service.recordDonation(request))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
    }
}
