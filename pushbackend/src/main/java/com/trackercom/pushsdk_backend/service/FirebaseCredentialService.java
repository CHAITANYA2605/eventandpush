package com.trackercom.pushsdk_backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.trackercom.pushsdk_backend.dto.FirebaseCredentialRequest;
import com.trackercom.pushsdk_backend.dto.FirebaseCredentialResponse;
import com.trackercom.pushsdk_backend.model.FirebaseCredential;
import com.trackercom.pushsdk_backend.repository.FirebaseCredentialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class FirebaseCredentialService {

    private final FirebaseCredentialRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, FirebaseApp> appCache = new ConcurrentHashMap<>();

    public FirebaseCredentialResponse save(FirebaseCredentialRequest request) {
        ParsedCredential parsed = parse(request.getServiceAccountJson());
        long now = System.currentTimeMillis();
        FirebaseCredential credential = repository.findByCompanyId(request.getCompanyId())
                .orElse(FirebaseCredential.builder()
                        .companyId(request.getCompanyId())
                        .createdAt(now)
                        .build());
        credential.setProjectId(parsed.projectId());
        credential.setClientEmail(parsed.clientEmail());
        credential.setServiceAccountJson(request.getServiceAccountJson());
        credential.setActive(true);
        credential.setUpdatedAt(now);
        FirebaseCredential saved = repository.save(credential);
        evictApp(request.getCompanyId());
        return toResponse(saved);
    }

    public Optional<FirebaseCredentialResponse> get(String companyId) {
        return repository.findByCompanyId(companyId).map(this::toResponse);
    }

    public FirebaseApp firebaseAppForCompany(String companyId) {
        if (companyId == null || companyId.isBlank()) {
            return FirebaseApp.getInstance();
        }
        return appCache.computeIfAbsent(companyId, this::buildApp);
    }

    private FirebaseApp buildApp(String companyId) {
        FirebaseCredential credential = repository.findByCompanyIdAndActiveTrue(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Firebase credentials are not configured for company " + companyId));
        try {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(new ByteArrayInputStream(
                            credential.getServiceAccountJson().getBytes(StandardCharsets.UTF_8)
                    )))
                    .build();
            String appName = "company-" + companyId;
            return FirebaseApp.getApps().stream()
                    .filter(app -> app.getName().equals(appName))
                    .findFirst()
                    .orElseGet(() -> FirebaseApp.initializeApp(options, appName));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Could not initialize Firebase for company " + companyId + ": " + ex.getMessage());
        }
    }

    private void evictApp(String companyId) {
        FirebaseApp cached = appCache.remove(companyId);
        if (cached != null) {
            cached.delete();
        }
    }

    private FirebaseCredentialResponse toResponse(FirebaseCredential credential) {
        return FirebaseCredentialResponse.builder()
                .companyId(credential.getCompanyId())
                .projectId(credential.getProjectId())
                .clientEmail(credential.getClientEmail())
                .active(credential.isActive())
                .updatedAt(credential.getUpdatedAt())
                .build();
    }

    private ParsedCredential parse(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            String projectId = root.path("project_id").asText();
            String clientEmail = root.path("client_email").asText();
            String privateKey = root.path("private_key").asText();
            if (projectId.isBlank() || clientEmail.isBlank() || privateKey.isBlank()) {
                throw new IllegalArgumentException("Firebase service account JSON must include project_id, client_email, and private_key");
            }
            return new ParsedCredential(projectId, clientEmail);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid Firebase service account JSON: " + ex.getMessage());
        }
    }

    private record ParsedCredential(String projectId, String clientEmail) {
    }
}
