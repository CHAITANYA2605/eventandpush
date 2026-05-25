package com.trackercom.mainbackend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tracked_events")
public class TrackedEvent {

    @Id
    private String id;
    @Indexed
    private String companyId;
    private String userId;
    private String deviceId;
    private String name;
    private Map<String, Object> properties;
    private Instant occurredAt;
    private Instant receivedAt;
}
