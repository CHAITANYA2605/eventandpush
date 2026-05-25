package com.trackercom.pushsdk_backend.service;


import com.trackercom.pushsdk_backend.model.Device;
import com.trackercom.pushsdk_backend.repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository repository;

    public Device register(Device device) {
        Device existingDevice = repository.findByUserId(device.getUserId());

        if (existingDevice != null) {
            existingDevice.setFcmToken(device.getFcmToken());
            existingDevice.setCreatedAt(System.currentTimeMillis());

            return repository.save(existingDevice);
        } else {
            device.setCreatedAt(System.currentTimeMillis());

            return repository.save(device);
        }
    }
}
