package com.trackercom.mainbackend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "subscriptions", indexes = @Index(name = "subscriptions_company_idx", columnList = "company_id", unique = true))
public class Subscription {

    @Id
    @UuidGenerator
    private String id;
    @Column(name = "company_id", nullable = false, unique = true)
    private String companyId;
    @Column(name = "plan_id")
    private String planId;
    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;
    private Instant trialEndsAt;
    private Instant currentPeriodStartsAt;
    private Instant currentPeriodEndsAt;
    private String paymentProviderCustomerId;
    private String paymentProviderSubscriptionId;
    private Instant createdAt;
    private Instant updatedAt;
}
