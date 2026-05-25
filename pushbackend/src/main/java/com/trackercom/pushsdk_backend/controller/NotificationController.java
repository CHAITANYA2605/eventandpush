package com.trackercom.pushsdk_backend.controller;

import com.trackercom.pushsdk_backend.dto.*;
import com.trackercom.pushsdk_backend.service.PushService;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final PushService pushService;

    @PostMapping("/send")
    public PushNotificationResponse send(
            @RequestBody @Valid PushNotificationRequest request) {

        pushService.send(
                request.getCompanyId(),
                request.getUserId(),
                request.getTitle(),
                request.getBody(),
                request.getData()
        );

        return PushNotificationResponse.builder()
                .status("SUCCESS")
                .message("Push triggered")
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @PostMapping("/sendtomulti")
    public PushNotificationResponse send(
            @RequestBody @Valid MultiplePushNotificationRequest request) {

        pushService.sendmulti(
                request.getCompanyId(),
                request.getUserId(),
                request.getTitle(),
                request.getBody(),
                request.getData()
        );

        return PushNotificationResponse.builder()
                .status("SUCCESS")
                .message("Push triggered")
                .timestamp(System.currentTimeMillis())
                .build();
    }
}
