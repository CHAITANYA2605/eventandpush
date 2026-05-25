package com.trackercom.pushsdk_backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeviceResponse {

    private String id;
    private String userId;
    private String fcmToken;
    private String platform;
    private long createdAt;
}
