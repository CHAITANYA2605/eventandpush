package com.trackercom.pushsdk_backend.repository;

import com.trackercom.pushsdk_backend.model.Device;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DeviceRepository extends MongoRepository<Device, String> {
    Device findByUserId(String userId);
}
