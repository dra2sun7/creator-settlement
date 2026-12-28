package com.example.demo.donation;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DonationController {

    private final DonationService donationService;

    public DonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    @PostMapping("/donations")
    public String donate(@RequestBody DonationRequest request) {
        boolean recorded = donationService.recordDonation(request);
        return recorded ? "후원 기록 완료" : "이미 기록된 후원";
    }
}
