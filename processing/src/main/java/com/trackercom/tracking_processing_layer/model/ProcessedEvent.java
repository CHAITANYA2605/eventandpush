package com.trackercom.tracking_processing_layer.model;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;


@Data
@Document(collection = "processed_events")
public class ProcessedEvent {

        @Id
        private String id; // same as RawEvent.id or new UUID (we'll reuse raw id for idempotency)
        private String appId;
        private String analyticsDatabase;
        private String userId;
        private String deviceId;
        private String eventName;
        private Map<String, Object> properties; // enriched properties
        private Map<String, Object> device; // flattened device info
        private Instant ingestedAt;
        private Instant processedAt;
        private String sessionId;
        private Map<String, Object> derived;

}
