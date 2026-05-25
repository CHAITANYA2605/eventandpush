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
@Table(name = "companies", indexes = {
        @Index(name = "companies_slug_idx", columnList = "slug", unique = true),
        @Index(name = "companies_app_id_idx", columnList = "app_id", unique = true)
})
public class Company {

    @Id
    @UuidGenerator
    private String id;
    private String name;
    @Column(nullable = false, unique = true)
    private String slug;
    @Column(name = "app_id", unique = true)
    private String appId;
    private String industry;
    private boolean financeTenant;
    private String dataIsolationMode;
    private String operationalDatabase;
    private String analyticsDatabase;
    private String analyticsPartition;
    private String website;
    @Enumerated(EnumType.STRING)
    private CompanyStatus status;
    private Instant trialStartedAt;
    private Instant trialEndsAt;
    private Instant createdAt;
    private Instant updatedAt;
}
