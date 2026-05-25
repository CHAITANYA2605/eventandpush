package com.trackercom.tracking_processing_layer.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Data
@Document(collection = "users")
public class UserProfile {
    @Id
    private String userId;
    private Instant createdAt;
    private Instant lastSeen;
    private Map<String, Object> lastDevice;
    private long totalEvents;
    private Map<String, Object> attributes;
}
