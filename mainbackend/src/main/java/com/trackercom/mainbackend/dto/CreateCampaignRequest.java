package com.trackercom.mainbackend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
public class CreateCampaignRequest {

    @NotBlank
    private String name;
    @NotBlank
    private String title;
    @NotBlank
    private String body;
    private String createdByMemberId;
    private List<String> targetUserIds;
    private Map<String, String> data;
    private Instant scheduledAt;
}
