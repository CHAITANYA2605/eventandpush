package com.trackercom.pushsdk_backend.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "notifications")
public class PushNotification {

    @Id
    private String id;

    private String companyId;
    private String title;
    private String body;
    private Map<String, String> data;
    private String userId;
    private long sentAt;
}
