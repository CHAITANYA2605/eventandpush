package com.trackercom.pushsdk_backend.repository;


import com.trackercom.pushsdk_backend.model.PushNotification;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PushNotificationRepository extends MongoRepository<PushNotification, String> {
}
