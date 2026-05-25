package com.trackercom.pushsdk_backend.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
@Slf4j
public class FirebaseConfig {

    @Value("${firebase.credentials-path}")
    private Resource credentials;

    @PostConstruct
    public void init() {
        try {
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(credentials.getInputStream()))
                        .build();

                FirebaseApp.initializeApp(options);
                log.info("Firebase initialized");
            }
        } catch (Exception e) {
            log.warn("Default Firebase credentials were not initialized. Tenant Firebase credentials from DB can still be used: {}", e.getMessage());
        }
    }
}
