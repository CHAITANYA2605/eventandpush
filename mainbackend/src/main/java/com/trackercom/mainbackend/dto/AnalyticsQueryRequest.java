package com.trackercom.mainbackend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class AnalyticsQueryRequest {

    @NotBlank
    private String sql;
    private Integer limit;
    private Map<String, String> variables;
}
