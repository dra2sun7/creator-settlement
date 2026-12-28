package com.example.demo.donation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    Optional<LedgerEntry> findByEventId(String eventId);

    @Query("select distinct e.creatorId from LedgerEntry e where e.recordedAt < :end")
    List<Long> findCreatorIdsRecordedBefore(LocalDateTime end);

    @Query("""
            select coalesce(sum(e.netAmount), 0) from LedgerEntry e
            where e.creatorId = :creatorId and e.recordedAt >= :start and e.recordedAt < :end
            """)
    long sumNetAmount(Long creatorId, LocalDateTime start, LocalDateTime end);
}
