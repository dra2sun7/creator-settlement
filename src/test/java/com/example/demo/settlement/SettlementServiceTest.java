package com.example.demo.settlement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.example.demo.donation.LedgerEntryRepository;

class SettlementServiceTest {

    private static final Long CREATOR = 7L;
    private static final YearMonth OCTOBER = YearMonth.of(2026, 10);
    private static final YearMonth NOVEMBER = YearMonth.of(2026, 11);
    private static final LocalDateTime NOVEMBER_START = LocalDateTime.of(2026, 11, 1, 0, 0);
    private static final LocalDateTime NOVEMBER_END = LocalDateTime.of(2026, 12, 1, 0, 0);

    private final LedgerEntryRepository ledgerEntryRepository = mock(LedgerEntryRepository.class);
    private final SettlementRepository settlementRepository = mock(SettlementRepository.class);
    private final SettlementService service =
            new SettlementService(ledgerEntryRepository, settlementRepository);

    @Test
    void 이월액과_순수익의_합이_최소_지급액_이상이면_전액_지급한다() {
        시월부터_활동한_크리에이터();
        정산_기록(OCTOBER, 30_000);
        십일월_순수익(27_000);

        service.settle(NOVEMBER);

        assertSaved(NOVEMBER, 30_000, 27_000, 57_000, 0);
    }

    @Test
    void 이월액과_순수익의_합이_최소_지급액보다_적으면_전액_이월한다() {
        시월부터_활동한_크리에이터();
        정산_기록(OCTOBER, 30_000);
        십일월_순수익(19_999);

        service.settle(NOVEMBER);

        assertSaved(NOVEMBER, 30_000, 19_999, 0, 49_999);
    }

    @Test
    void 후원이_없던_달에는_이월액이_그대로_넘어간다() {
        시월부터_활동한_크리에이터();
        정산_기록(OCTOBER, 12_000);
        십일월_순수익(0);

        service.settle(NOVEMBER);

        assertSaved(NOVEMBER, 12_000, 0, 0, 12_000);
    }

    @Test
    void 이미_정산한_크리에이터는_다시_저장하지_않는다() {
        시월부터_활동한_크리에이터();
        정산_기록(OCTOBER, 30_000);
        정산_기록(NOVEMBER, 0);

        service.settle(NOVEMBER);

        verify(settlementRepository, never()).save(any());
    }

    @Test
    void 이전_달_정산이_빠졌으면_아무것도_저장하지_않고_멈춘다() {
        시월부터_활동한_크리에이터();
        십일월_순수익(27_000);

        assertThatThrownBy(() -> service.settle(NOVEMBER))
                .isInstanceOf(IllegalStateException.class);
        verify(settlementRepository, never()).save(any());
    }

    @Test
    void 아직_끝나지_않은_달은_정산하지_않는다() {
        YearMonth thisMonth = YearMonth.now(ZoneId.of("Asia/Seoul"));

        assertThatThrownBy(() -> service.settle(thisMonth))
                .isInstanceOf(IllegalArgumentException.class);
        verify(settlementRepository, never()).save(any());
    }

    @Test
    void 최종_정산은_최소_지급액보다_적어도_전액_지급한다() {
        YearMonth thisMonth = YearMonth.now(ZoneId.of("Asia/Seoul"));
        LocalDateTime start = thisMonth.atDay(1).atStartOfDay();
        LocalDateTime end = thisMonth.plusMonths(1).atDay(1).atStartOfDay();
        when(ledgerEntryRepository.findCreatorIdsRecordedBefore(any())).thenReturn(List.of(CREATOR));
        정산_기록(thisMonth.minusMonths(1), 12_000);
        when(ledgerEntryRepository.sumNetAmount(CREATOR, start, end)).thenReturn(3_000L);

        service.settleFinal();

        assertSaved(thisMonth, 12_000, 3_000, 15_000, 0);
    }

    @Test
    void 최종_정산도_이전_달_정산이_빠졌으면_아무것도_저장하지_않고_멈춘다() {
        when(ledgerEntryRepository.findCreatorIdsRecordedBefore(any())).thenReturn(List.of(CREATOR));

        assertThatThrownBy(() -> service.settleFinal())
                .isInstanceOf(IllegalStateException.class);
        verify(settlementRepository, never()).save(any());
    }

    private void 시월부터_활동한_크리에이터() {
        when(ledgerEntryRepository.findCreatorIdsRecordedBefore(NOVEMBER_START)).thenReturn(List.of(CREATOR));
        when(ledgerEntryRepository.findCreatorIdsRecordedBefore(NOVEMBER_END)).thenReturn(List.of(CREATOR));
    }

    private void 정산_기록(YearMonth month, long carriedOut) {
        when(settlementRepository.findByCreatorIdAndSettlementMonth(CREATOR, month.atDay(1)))
                .thenReturn(Optional.of(new Settlement(CREATOR, month, 0, carriedOut, 50_000)));
    }

    private void 십일월_순수익(long netAmount) {
        when(ledgerEntryRepository.sumNetAmount(CREATOR, NOVEMBER_START, NOVEMBER_END)).thenReturn(netAmount);
    }

    private void assertSaved(YearMonth month, long carriedIn, long netAmount, long payoutAmount, long carriedOut) {
        ArgumentCaptor<Settlement> saved = ArgumentCaptor.forClass(Settlement.class);
        verify(settlementRepository).save(saved.capture());
        assertThat(saved.getValue())
                .extracting("creatorId", "settlementMonth", "carriedIn", "netAmount", "payoutAmount", "carriedOut")
                .containsExactly(CREATOR, month.atDay(1), carriedIn, netAmount, payoutAmount, carriedOut);
    }
}
