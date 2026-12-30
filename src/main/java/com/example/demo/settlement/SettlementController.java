package com.example.demo.settlement;

import java.time.YearMonth;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SettlementController {

    private final SettlementService settlementService;
    private final SettlementVerificationService verificationService;

    public SettlementController(SettlementService settlementService,
                                SettlementVerificationService verificationService) {
        this.settlementService = settlementService;
        this.verificationService = verificationService;
    }

    @PostMapping("/settlements")
    public ResponseEntity<String> settle(@RequestParam YearMonth month) {
        try {
            settlementService.settle(month);
            return ResponseEntity.ok("정산 완료: " + month);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PostMapping("/settlements/final")
    public ResponseEntity<String> settleFinal() {
        try {
            settlementService.settleFinal();
            return ResponseEntity.ok("최종 정산 완료");
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @GetMapping("/settlements/verification")
    public List<String> verify(@RequestParam YearMonth month) {
        return verificationService.verify(month);
    }
}
