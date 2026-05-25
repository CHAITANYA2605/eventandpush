package com.trackercom.mainbackend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class EventBatchRequest {

    @NotBlank
    private String userId;
    private String deviceId;
    private Map<String, Object> deviceInfo;
    @Valid
    @NotEmpty
    private List<EventItem> events;

    @Data
    public static class EventItem {
        @NotBlank
        private String name;
        private Map<String, Object> properties;
        private String occurredAt;
    }
}
