package com.trackercom.pushsdk_backend.dto;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PushNotificationResponse {

    private String status;      // SUCCESS / FAILED
    private String message;
    private long timestamp;
}
