package com.trackercom.mainbackend.service;

import com.trackercom.mainbackend.model.ApiKey;
import com.trackercom.mainbackend.repository.ApiKeyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public ApiKey create(String companyId, String name) {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        ApiKey apiKey = ApiKey.builder()
                .companyId(companyId)
                .name(name)
                .key("trk_" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes))
                .active(true)
                .createdAt(Instant.now())
                .build();
        return apiKeyRepository.save(apiKey);
    }

    public ApiKey requireActiveKey(String key) {
        ApiKey apiKey = apiKeyRepository.findByKeyAndActiveTrue(key)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or inactive API key"));
        apiKey.setLastUsedAt(Instant.now());
        return apiKeyRepository.save(apiKey);
    }

    public List<ApiKey> list(String companyId) {
        return apiKeyRepository.findByCompanyId(companyId);
    }
}
