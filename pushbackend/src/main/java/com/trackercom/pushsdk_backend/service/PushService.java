package com.trackercom.pushsdk_backend.service;

import com.google.firebase.messaging.*;
import com.trackercom.pushsdk_backend.model.Device;
import com.trackercom.pushsdk_backend.model.PushNotification;
import com.trackercom.pushsdk_backend.repository.DeviceRepository;
import com.trackercom.pushsdk_backend.repository.PushNotificationRepository;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PushService {

    private final DeviceRepository deviceRepository;
    private final PushNotificationRepository notificationRepository;
    private final FirebaseCredentialService firebaseCredentialService;

    @Async
    public void send(String companyId, String userId, String title, String body, Map<String, String> data) {
        Map<String, String> safeData = data == null ? new HashMap<>() : data;
        if (userId == null || userId.isBlank()) {
            try {
                Message message = Message.builder()
                        .setTopic("all")
                        .setNotification(
                                Notification.builder()
                                        .setTitle(title)
                                        .setBody(body)
                                        .build()
                        )
                        .putAllData(safeData)
                        .build();

        var est=FirebaseMessaging.getInstance(firebaseCredentialService.firebaseAppForCompany(companyId)).send(message);
                log.info("Broadcast push sent to topic: all++++"+est);

            } catch (Exception e) {
                log.error("Broadcast push failed", e);
            }

            notificationRepository.save(
                    PushNotification.builder()
                            .companyId(companyId)
                            .userId(null)
                            .title(title)
                            .body(body)
                            .data(safeData)
                            .sentAt(System.currentTimeMillis())
                            .build()
            );
            return;
        }

        // =========================
        // SEND TO SINGLE USER
        // =========================
        Device devices = deviceRepository.findByUserId(userId);

            try {
                Message message = Message.builder()
                        .setToken(devices.getFcmToken())
                        .setNotification(
                                Notification.builder()
                                        .setTitle(title)
                                        .setBody(body)
                                        .build()
                        )
                        .putAllData(safeData)
                        .build();

                FirebaseMessaging.getInstance(firebaseCredentialService.firebaseAppForCompany(companyId)).send(message);
                log.info("Push sent to {}", devices.getFcmToken());

            } catch (Exception e) {
                log.error("Push failed for {}", devices.getFcmToken(), e);
            }


        notificationRepository.save(
                PushNotification.builder()
                        .companyId(companyId)
                        .userId(userId)
                        .title(title)
                        .body(body)
                        .data(safeData)
                        .sentAt(System.currentTimeMillis())
                        .build()
        );
    }

    public void sendmulti(String companyId, @NotBlank List<String> userId, @NotBlank String title, @NotBlank String body, Map<String, String> data) {
        Map<String, String> safeData = data == null ? new HashMap<>() : data;
        List<Device> devices = new ArrayList<>();

        for (int i = 0; i < userId.size(); i++) {
            devices.add(deviceRepository.findByUserId(userId.get(i)));
        }
        for (Device device : devices) {
            try {
                Message message = Message.builder()
                        .setToken(device.getFcmToken())
                        .setNotification(
                                Notification.builder()
                                        .setTitle(title)
                                        .setBody(body)
                                        .build()
                        )
                        .putAllData(safeData)
                        .build();

                FirebaseMessaging.getInstance(firebaseCredentialService.firebaseAppForCompany(companyId)).send(message);
                log.info("Push sent to {}", device.getFcmToken());

            } catch (Exception e) {
                log.error("Push failed for {}", device.getFcmToken(), e);
            }
            notificationRepository.save(
                    PushNotification.builder()
                            .companyId(companyId)
                            .userId(device.getUserId())
                            .title(title)
                            .body(body)
                            .data(safeData)
                            .sentAt(System.currentTimeMillis())
                            .build()
            );
        }

    }
}
