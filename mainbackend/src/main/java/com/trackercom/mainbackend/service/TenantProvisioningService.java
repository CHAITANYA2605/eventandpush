package com.trackercom.mainbackend.service;

import com.trackercom.mainbackend.config.TrackerProperties;
import com.trackercom.mainbackend.model.Company;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class TenantProvisioningService {

    private final TrackerProperties trackerProperties;
    private final RestTemplate restTemplate;

    public String analyticsDatabaseFor(String companyName, boolean financeTenant) {
        if (!financeTenant) {
            return trackerProperties.getClickhouseDatabase();
        }
        return trackerProperties.getFinanceAnalyticsDatabasePrefix() + slug(companyName);
    }

    public void provision(Company company) {
        String analyticsDatabase = company.getAnalyticsDatabase() == null || company.getAnalyticsDatabase().isBlank()
                ? trackerProperties.getClickhouseDatabase()
                : company.getAnalyticsDatabase();
        try {
            execute("CREATE DATABASE IF NOT EXISTS " + ident(analyticsDatabase));
            execute("""
                    CREATE TABLE IF NOT EXISTS %s.processed_events (
                      id String,
                      appId String,
                      analyticsDatabase String,
                      userId String,
                      deviceId String,
                      eventName String,
                      properties String,
                      device String,
                      derived String,
                      ingestedAt String,
                      processedAt String,
                      sessionId String
                    )
                    ENGINE = MergeTree
                    PARTITION BY appId
                    ORDER BY (appId, eventName, userId, processedAt)
                    """.formatted(ident(analyticsDatabase)));
            execute("ALTER TABLE " + ident(analyticsDatabase) + ".processed_events ADD COLUMN IF NOT EXISTS analyticsDatabase String AFTER appId");
            execute("""
                    CREATE TABLE IF NOT EXISTS %s.tenant_partitions (
                      companyId String,
                      appId String,
                      isolationMode String,
                      operationalDatabase String,
                      analyticsDatabase String,
                      createdAt DateTime DEFAULT now()
                    )
                    ENGINE = ReplacingMergeTree(createdAt)
                    ORDER BY (companyId, appId)
                    """.formatted(ident(analyticsDatabase)));
            execute("""
                    INSERT INTO %s.tenant_partitions
                    (companyId, appId, isolationMode, operationalDatabase, analyticsDatabase)
                    VALUES (%s, %s, %s, %s, %s)
                    """.formatted(
                    ident(analyticsDatabase),
                    quote(company.getId()),
                    quote(company.getAppId()),
                    quote(company.getDataIsolationMode()),
                    quote(company.getOperationalDatabase()),
                    quote(analyticsDatabase)
            ));
        } catch (Exception ex) {
            log.warn("Could not provision tenant analytics database for company {}: {}", company.getId(), ex.getMessage());
        }
    }

    private void execute(String sql) {
        String url = UriComponentsBuilder.fromUriString(trackerProperties.getClickhouseUrl()).toUriString();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setBasicAuth(trackerProperties.getClickhouseUsername(), trackerProperties.getClickhousePassword(), StandardCharsets.UTF_8);
        restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(sql, headers), String.class);
    }

    private String ident(String value) {
        if (value == null || !value.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw new IllegalArgumentException("Invalid ClickHouse identifier");
        }
        return value;
    }

    private String quote(String value) {
        return "'" + String.valueOf(value == null ? "" : value).replace("\\", "\\\\").replace("'", "''") + "'";
    }

    private String slug(String value) {
        String normalized = Normalizer.normalize(value == null ? "company" : value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("(^_+|_+$)", "");
        return normalized.isBlank() ? "company" : normalized;
    }
}
