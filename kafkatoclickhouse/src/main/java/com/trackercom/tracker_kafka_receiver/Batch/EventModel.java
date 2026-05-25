package com.trackercom.tracker_kafka_receiver.Batch;


import lombok.Data;

import java.util.UUID;

@Data
public class EventModel {
    private UUID id;
    private String appId;
    private String analyticsDatabase;
    private String userId;
    private String deviceId;
    private String eventName;

    private Object properties;   // JSON saved as string
    private Object device;       // JSON saved as string
    private Object derived;      // JSON saved as string

    private String ingestedAt;
    private String processedAt;
    private String sessionId;
}
