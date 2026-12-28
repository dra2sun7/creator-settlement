package com.example.demo.donation;

public record DonationRequest(String eventId, Long creatorId, long amount) {
}
