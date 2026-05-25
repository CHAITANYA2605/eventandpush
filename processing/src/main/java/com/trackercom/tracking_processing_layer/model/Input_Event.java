package com.trackercom.tracking_processing_layer.model;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;


@Data
@Document(collection = "user_events")
public class Input_Event {

        @Id
        private String id;            // unique id from ingestion (UUID)
        private String appId;
        private String analyticsDatabase;
        private String userId;
        private String deviceId;
        private String eventName;
        private boolean processed=false;
        private Instant processedAt;
        private Map<String, Object> properties;
        private Map<String, Object> deviceInfo;
        private Instant ingestedAt;

}
