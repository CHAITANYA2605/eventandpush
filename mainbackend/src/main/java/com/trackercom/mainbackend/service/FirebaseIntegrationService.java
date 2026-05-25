package com.trackercom.mainbackend.service;

import com.trackercom.mainbackend.config.TrackerProperties;
import com.trackercom.mainbackend.dto.FirebaseCredentialRequest;
import com.trackercom.mainbackend.dto.FirebaseCredentialResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class FirebaseIntegrationService {

    private final TrackerProperties trackerProperties;
    private final RestTemplate restTemplate;

    public Object save(String companyId, FirebaseCredentialRequest request) {
        Map<String, String> payload = Map.of(
                "companyId", companyId,
                "serviceAccountJson", request.getServiceAccountJson()
        );
        return restTemplate.postForObject(
                trackerProperties.getPushServiceUrl() + "/api/v1/firebase/credentials",
                payload,
                Object.class
        );
    }

    public Object get(String companyId) {
        return restTemplate.getForObject(
                trackerProperties.getPushServiceUrl() + "/api/v1/firebase/credentials/" + companyId,
                Object.class
        );
    }
}
