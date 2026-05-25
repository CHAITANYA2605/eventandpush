package com.trackercom.pushsdk_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class PushNotificationRequest {

    @NotBlank
    private String companyId;

    private String userId;


    @NotBlank
    private String title;

    @NotBlank
    private String body;

    // optional deep-link / metadata
    private Map<String, String> data;
}
