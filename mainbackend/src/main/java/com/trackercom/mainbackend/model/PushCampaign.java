package com.trackercom.mainbackend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "push_campaigns")
public class PushCampaign {

    @Id
    private String id;
    @Indexed
    private String companyId;
    private String createdByMemberId;
    private String name;
    private String title;
    private String body;
    private List<String> targetUserIds;
    private Map<String, String> data;
    private CampaignStatus status;
    private Instant scheduledAt;
    private Instant sentAt;
    private Instant createdAt;
}
