package com.trackercom.pushsdk_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeviceRegisterRequest {

    @NotBlank
    private String userId;

    @NotBlank
    private String fcmToken;

    @NotBlank
    private String platform; // android | ios
}

