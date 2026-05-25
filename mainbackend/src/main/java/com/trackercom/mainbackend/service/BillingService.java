package com.trackercom.mainbackend.service;

import com.trackercom.mainbackend.config.TrackerProperties;
import com.trackercom.mainbackend.dto.CheckoutRequest;
import com.trackercom.mainbackend.dto.UsageSummary;
import com.trackercom.mainbackend.model.*;
import com.trackercom.mainbackend.repository.CompanyRepository;
import com.trackercom.mainbackend.repository.PlanRepository;
import com.trackercom.mainbackend.repository.SubscriptionRepository;
import com.trackercom.mainbackend.repository.TrackedEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BillingService {

    private final TrackerProperties trackerProperties;
    private final CompanyRepository companyRepository;
    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final TrackedEventRepository trackedEventRepository;

    public Subscription startTrial(String companyId) {
        Instant now = Instant.now();
        Instant trialEndsAt = now.plus(trackerProperties.getTrialDays(), ChronoUnit.DAYS);
        return subscriptionRepository.save(Subscription.builder()
                .companyId(companyId)
                .status(SubscriptionStatus.TRIALING)
                .trialEndsAt(trialEndsAt)
                .currentPeriodStartsAt(now)
                .currentPeriodEndsAt(trialEndsAt)
                .createdAt(now)
                .updatedAt(now)
                .build());
    }

    public Map<String, String> createCheckout(String companyId, CheckoutRequest request) {
        Plan plan = planRepository.findById(request.getPlanId())
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
        Subscription subscription = subscriptionRepository.findByCompanyId(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
        subscription.setPlanId(plan.getId());
        subscription.setUpdatedAt(Instant.now());
        subscriptionRepository.save(subscription);

        return Map.of(
                "provider", "stub",
                "checkoutUrl", "/api/v1/billing/companies/" + companyId + "/activate?planId=" + plan.getId(),
                "message", "Connect Stripe/Razorpay here. This stub records plan intent and can activate the subscription."
        );
    }

    public Subscription activate(String companyId, String planId) {
        Instant now = Instant.now();
        companyRepository.findById(companyId).ifPresent(company -> {
            company.setStatus(CompanyStatus.ACTIVE);
            company.setUpdatedAt(now);
            companyRepository.save(company);
        });

        Subscription subscription = subscriptionRepository.findByCompanyId(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
        subscription.setPlanId(planId);
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setCurrentPeriodStartsAt(now);
        subscription.setCurrentPeriodEndsAt(now.plus(30, ChronoUnit.DAYS));
        subscription.setUpdatedAt(now);
        return subscriptionRepository.save(subscription);
    }

    public UsageSummary usage(String companyId) {
        Subscription subscription = subscriptionRepository.findByCompanyId(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
        Instant start = subscription.getCurrentPeriodStartsAt();
        Instant end = subscription.getCurrentPeriodEndsAt();
        long events = trackedEventRepository.countByCompanyIdAndReceivedAtBetween(companyId, start, end);
        boolean trialActive = subscription.getStatus() == SubscriptionStatus.TRIALING && Instant.now().isBefore(subscription.getTrialEndsAt());
        return UsageSummary.builder()
                .companyId(companyId)
                .eventsThisPeriod(events)
                .periodStartsAt(start)
                .periodEndsAt(end)
                .trialActive(trialActive)
                .paymentRequired(!trialActive && subscription.getStatus() != SubscriptionStatus.ACTIVE)
                .build();
    }

    public List<Plan> activePlans() {
        return planRepository.findByActiveTrue();
    }

    public void ensureDefaultPlans() {
        if (!planRepository.findAll().isEmpty()) {
            return;
        }
        Instant now = Instant.now();
        planRepository.save(Plan.builder()
                .name("Starter")
                .monthlyPrice(BigDecimal.valueOf(29))
                .includedEvents(100_000)
                .includedPushes(25_000)
                .maxMembers(5)
                .active(true)
                .createdAt(now)
                .build());
        planRepository.save(Plan.builder()
                .name("Growth")
                .monthlyPrice(BigDecimal.valueOf(99))
                .includedEvents(1_000_000)
                .includedPushes(250_000)
                .maxMembers(25)
                .active(true)
                .createdAt(now)
                .build());
    }
}
