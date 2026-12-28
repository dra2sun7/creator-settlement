package com.example.demo.settlement;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    Optional<Settlement> findByCreatorIdAndSettlementMonth(Long creatorId, LocalDate settlementMonth);
}
