package com.trackercom.mainbackend.service;

import com.trackercom.mainbackend.config.TrackerProperties;
import com.trackercom.mainbackend.dto.EventBatchRequest;
import com.trackercom.mainbackend.model.ApiKey;
import com.trackercom.mainbackend.model.Company;
import com.trackercom.mainbackend.model.TrackedEvent;
import com.trackercom.mainbackend.repository.TrackedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventTrackingService {

    private static final DateTimeFormatter COMPACT_OFFSET_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ");

    private final TrackerProperties trackerProperties;
    private final ApiKeyService apiKeyService;
    private final CompanyService companyService;
    private final TrackedEventRepository trackedEventRepository;
    private final RestTemplate restTemplate;

    public List<TrackedEvent> ingest(String authorizationHeader, EventBatchRequest request) {
        ApiKey apiKey = apiKeyService.requireActiveKey(readBearerToken(authorizationHeader));
        Instant receivedAt = Instant.now();
        List<TrackedEvent> events = request.getEvents().stream()
                .map(event -> TrackedEvent.builder()
                        .companyId(apiKey.getCompanyId())
                        .userId(request.getUserId())
                        .deviceId(request.getDeviceId())
                        .name(event.getName())
                        .properties(event.getProperties())
                        .occurredAt(parseOccurredAt(event.getOccurredAt(), receivedAt))
                        .receivedAt(receivedAt)
                        .build())
                .toList();

        List<TrackedEvent> savedEvents = trackedEventRepository.saveAll(events);
        Company company = companyService.ensureAppId(apiKey.getCompanyId());
        forwardToIngestion(company.getAppId(), company.getAnalyticsDatabase(), request);
        return savedEvents;
    }

    private void forwardToIngestion(String appId, String analyticsDatabase, EventBatchRequest request) {
        Map<String, Object> payload = Map.of(
                "userid", request.getUserId(),
                "deviceid", request.getDeviceId() == null ? "" : request.getDeviceId(),
                "deviceinfo", request.getDeviceInfo() == null ? Map.of() : request.getDeviceInfo(),
                "events", request.getEvents().stream()
                        .map(event -> Map.of(
                                "name", event.getName(),
                                "properties", event.getProperties() == null ? Map.of() : event.getProperties(),
                                "timestamp", parseOccurredAt(event.getOccurredAt(), Instant.now()),
                                "time", parseOccurredAt(event.getOccurredAt(), Instant.now())
                        ))
                        .toList()
        );

        try {
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("x-app-id", appId);
            headers.set("x-analytics-database", analyticsDatabase);
            restTemplate.postForEntity(
                    trackerProperties.getIngestionServiceUrl() + "/api/v1/ingest",
                    new org.springframework.http.HttpEntity<>(payload, headers),
                    String.class
            );
        } catch (Exception ex) {
            log.warn("Could not forward event batch to ingestion service: {}", ex.getMessage());
        }
    }

    private Instant parseOccurredAt(String value, Instant fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException ignored) {
            try {
                return OffsetDateTime.parse(value, COMPACT_OFFSET_FORMAT).toInstant();
            } catch (DateTimeParseException ignoredAgain) {
                return fallback;
            }
        }
    }

    private String readBearerToken(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new IllegalArgumentException("Authorization header is required");
        }
        if (authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring("Bearer ".length());
        }
        return authorizationHeader;
    }
}
