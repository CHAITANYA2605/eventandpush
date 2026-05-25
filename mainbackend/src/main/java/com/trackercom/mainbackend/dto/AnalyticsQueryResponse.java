package com.trackercom.mainbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsQueryResponse {

    private String executedSql;
    private List<Map<String, Object>> rows;
    private Map<String, Object> statistics;
}
