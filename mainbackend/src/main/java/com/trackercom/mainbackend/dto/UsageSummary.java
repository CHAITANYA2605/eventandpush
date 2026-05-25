package com.trackercom.mainbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsageSummary {

    private String companyId;
    private long eventsThisPeriod;
    private Instant periodStartsAt;
    private Instant periodEndsAt;
    private boolean trialActive;
    private boolean paymentRequired;
}
