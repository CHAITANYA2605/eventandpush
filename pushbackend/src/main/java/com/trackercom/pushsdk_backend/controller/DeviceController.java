package com.trackercom.pushsdk_backend.controller;


import com.trackercom.pushsdk_backend.dto.*;
import com.trackercom.pushsdk_backend.model.Device;
import com.trackercom.pushsdk_backend.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService service;

    @PostMapping("/register")
    public DeviceResponse register(@RequestBody @Valid DeviceRegisterRequest request) {

        Device device = Device.builder()
                .userId(request.getUserId())
                .fcmToken(request.getFcmToken())
                .platform(request.getPlatform())
                .build();

        Device saved = service.register(device);

        return DeviceResponse.builder()
                .id(saved.getId())
                .userId(saved.getUserId())
                .fcmToken(saved.getFcmToken())
                .platform(saved.getPlatform())
                .createdAt(saved.getCreatedAt())
                .build();
    }
}
