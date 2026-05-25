package com.trackercom.pushsdk_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class MultiplePushNotificationRequest {

    @NotBlank
    private String companyId;

    @NotBlank
    private List<String> userId;


    @NotBlank
    private String title;

    @NotBlank
    private String body;

    // optional deep-link / metadata
    private Map<String, String> data;
}
