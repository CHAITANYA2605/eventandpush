package com.trackercom.mainbackend.service;

import com.trackercom.mainbackend.config.TrackerProperties;
import com.trackercom.mainbackend.dto.AddMemberRequest;
import com.trackercom.mainbackend.dto.CompanyOnboardingResponse;
import com.trackercom.mainbackend.dto.CreateCompanyRequest;
import com.trackercom.mainbackend.model.*;
import com.trackercom.mainbackend.repository.CompanyMemberRepository;
import com.trackercom.mainbackend.repository.CompanyRepository;
import com.trackercom.mainbackend.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final TrackerProperties trackerProperties;
    private final CompanyRepository companyRepository;
    private final CompanyMemberRepository memberRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ApiKeyService apiKeyService;
    private final BillingService billingService;
    private final PasswordEncoder passwordEncoder;
    private final TenantProvisioningService tenantProvisioningService;

    public CompanyOnboardingResponse onboard(CreateCompanyRequest request) {
        Instant now = Instant.now();
        Instant trialEndsAt = now.plus(trackerProperties.getTrialDays(), ChronoUnit.DAYS);
        boolean financeTenant = request.isFinanceCompany() || "finance".equalsIgnoreCase(String.valueOf(request.getIndustry()));
        String appId = generateUniqueAppId();
        String analyticsDatabase = tenantProvisioningService.analyticsDatabaseFor(request.getCompanyName(), financeTenant);
        Company company = companyRepository.save(Company.builder()
                .name(request.getCompanyName())
                .slug(uniqueSlug(request.getCompanyName()))
                .appId(appId)
                .industry(request.getIndustry())
                .financeTenant(financeTenant)
                .dataIsolationMode(financeTenant ? "DEDICATED_ANALYTICS_DATABASE" : "SHARED_PARTITION")
                .operationalDatabase(trackerProperties.getSharedOperationalDatabase())
                .analyticsDatabase(analyticsDatabase)
                .analyticsPartition(appId)
                .website(request.getWebsite())
                .status(CompanyStatus.TRIALING)
                .trialStartedAt(now)
                .trialEndsAt(trialEndsAt)
                .createdAt(now)
                .updatedAt(now)
                .build());
        tenantProvisioningService.provision(company);

        CompanyMember owner = memberRepository.save(CompanyMember.builder()
                .companyId(company.getId())
                .name(request.getOwnerName())
                .email(request.getOwnerEmail().toLowerCase(Locale.ROOT))
                .passwordHash(request.getOwnerPassword() == null || request.getOwnerPassword().isBlank()
                        ? null
                        : passwordEncoder.encode(request.getOwnerPassword()))
                .role(MemberRole.OWNER)
                .active(true)
                .invitedAt(now)
                .joinedAt(now)
                .build());

        Subscription subscription = billingService.startTrial(company.getId());
        ApiKey apiKey = apiKeyService.create(company.getId(), "Default server key");
        return CompanyOnboardingResponse.builder()
                .company(company)
                .owner(owner)
                .subscription(subscription)
                .apiKey(apiKey)
                .build();
    }

    public Company getCompany(String companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Company not found"));
    }

    @Transactional
    public Company ensureAppId(String companyId) {
        Company company = getCompany(companyId);
        boolean changed = false;
        if (company.getAppId() == null || company.getAppId().isBlank()) {
            company.setAppId(generateUniqueAppId());
            changed = true;
        }
        if (company.getAnalyticsPartition() == null || company.getAnalyticsPartition().isBlank()) {
            company.setAnalyticsPartition(company.getAppId());
            changed = true;
        }
        if (company.getOperationalDatabase() == null || company.getOperationalDatabase().isBlank()) {
            company.setOperationalDatabase(trackerProperties.getSharedOperationalDatabase());
            changed = true;
        }
        if (company.getAnalyticsDatabase() == null || company.getAnalyticsDatabase().isBlank()) {
            company.setAnalyticsDatabase(tenantProvisioningService.analyticsDatabaseFor(company.getName(), company.isFinanceTenant()));
            changed = true;
        }
        if (company.getDataIsolationMode() == null || company.getDataIsolationMode().isBlank()) {
            company.setDataIsolationMode(company.isFinanceTenant() ? "DEDICATED_ANALYTICS_DATABASE" : "SHARED_PARTITION");
            changed = true;
        }
        if (changed) {
            company.setUpdatedAt(Instant.now());
            Company saved = companyRepository.save(company);
            tenantProvisioningService.provision(saved);
            return saved;
        }
        tenantProvisioningService.provision(company);
        return company;
    }

    @Transactional
    public Company regenerateAppId(String companyId) {
        Company company = getCompany(companyId);
        company.setAppId(generateUniqueAppId());
        company.setAnalyticsPartition(company.getAppId());
        company.setUpdatedAt(Instant.now());
        Company saved = companyRepository.save(company);
        tenantProvisioningService.provision(saved);
        return saved;
    }

    public List<CompanyMember> members(String companyId) {
        return memberRepository.findByCompanyId(companyId);
    }

    public CompanyMember addMember(String companyId, AddMemberRequest request) {
        Company company = getCompany(companyId);
        Subscription subscription = subscriptionRepository.findByCompanyId(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
        long activeMembers = memberRepository.countByCompanyIdAndActiveTrue(companyId);
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE && Instant.now().isAfter(subscription.getTrialEndsAt())) {
            company.setStatus(CompanyStatus.PAYMENT_DUE);
            company.setUpdatedAt(Instant.now());
            companyRepository.save(company);
            throw new IllegalStateException("Trial expired. Please activate a paid plan before adding members.");
        }
        if (activeMembers >= 5 && subscription.getPlanId() == null) {
            throw new IllegalStateException("Trial accounts can add up to 5 members.");
        }
        return memberRepository.save(CompanyMember.builder()
                .companyId(companyId)
                .name(request.getName())
                .email(request.getEmail().toLowerCase(Locale.ROOT))
                .role(request.getRole())
                .active(true)
                .invitedAt(Instant.now())
                .build());
    }

    private String uniqueSlug(String companyName) {
        String normalized = Normalizer.normalize(companyName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        String base = normalized.isBlank() ? "company" : normalized;
        String slug = base;
        while (companyRepository.findBySlug(slug).isPresent()) {
            slug = base + "-" + UUID.randomUUID().toString().substring(0, 8);
        }
        return slug;
    }

    private String generateUniqueAppId() {
        String appId;
        do {
            appId = "app_" + UUID.randomUUID().toString().replace("-", "");
        } while (companyRepository.findByAppId(appId).isPresent());
        return appId;
    }
}
