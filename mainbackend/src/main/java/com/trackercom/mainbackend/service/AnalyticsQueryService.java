package com.trackercom.mainbackend.service;

import com.trackercom.mainbackend.config.TrackerProperties;
import com.trackercom.mainbackend.dto.AnalyticsQueryRequest;
import com.trackercom.mainbackend.dto.AnalyticsQueryResponse;
import com.trackercom.mainbackend.model.Company;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AnalyticsQueryService {

    private static final Pattern FORBIDDEN = Pattern.compile("\\b(insert|update|delete|alter|drop|truncate|create|grant|revoke|optimize|system)\\b", Pattern.CASE_INSENSITIVE);

    private final TrackerProperties trackerProperties;
    private final CompanyService companyService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public AnalyticsQueryResponse run(String companyId, AnalyticsQueryRequest request) {
        Company company = companyService.ensureAppId(companyId);
        String sql = normalizeSql(request.getSql());
        assertSafe(sql);
        sql = applyTenant(sql, company.getAppId());
        sql = applyVariables(sql, request.getVariables());
        sql = applyLimit(sql, request.getLimit());

        String url = UriComponentsBuilder.fromUriString(trackerProperties.getClickhouseUrl())
                .queryParam("database", company.getAnalyticsDatabase() == null ? trackerProperties.getClickhouseDatabase() : company.getAnalyticsDatabase())
                .queryParam("default_format", "JSON")
                .toUriString();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setBasicAuth(trackerProperties.getClickhouseUsername(), trackerProperties.getClickhousePassword(), StandardCharsets.UTF_8);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(sql, headers), String.class);

        return parse(sql, response.getBody());
    }

    private String normalizeSql(String sql) {
        return sql.trim().replaceAll(";+$", "");
    }

    private void assertSafe(String sql) {
        String lower = sql.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("select") && !lower.startsWith("with")) {
            throw new IllegalArgumentException("Only SELECT analytics queries are allowed.");
        }
        if (FORBIDDEN.matcher(sql).find()) {
            throw new IllegalArgumentException("Analytics queries cannot mutate ClickHouse data.");
        }
        if (!sql.contains("{{appId}}") && !sql.contains(":appId") && !sql.contains("{{companyId}}") && !sql.contains(":companyId")) {
            throw new IllegalArgumentException("Query must include {{appId}} or :appId so results stay tenant scoped.");
        }
    }

    private String applyTenant(String sql, String appId) {
        String quoted = quote(appId);
        return sql.replace("{{appId}}", quoted)
                .replace(":appId", quoted)
                .replace("{{companyId}}", quoted)
                .replace(":companyId", quoted);
    }

    private String applyVariables(String sql, Map<String, String> variables) {
        if (variables == null) {
            return sql;
        }
        String resolved = sql;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String token = "{{" + entry.getKey() + "}}";
            if (!"companyId".equals(entry.getKey()) && !"appId".equals(entry.getKey()) && resolved.contains(token)) {
                resolved = resolved.replace(token, quote(entry.getValue()));
            }
        }
        return resolved;
    }

    private String applyLimit(String sql, Integer limit) {
        String cappedSql = sql.matches("(?is).*\\blimit\\s+\\d+.*") ? sql : sql + " LIMIT " + Math.min(Optional.ofNullable(limit).orElse(100), 1000);
        return cappedSql.matches("(?is).*\\bformat\\s+json\\s*$") ? cappedSql : cappedSql + " FORMAT JSON";
    }

    private String quote(String value) {
        return "'" + value.replace("\\", "\\\\").replace("'", "''") + "'";
    }

    private AnalyticsQueryResponse parse(String sql, String body) {
        try {
            Map<String, Object> parsed = objectMapper.readValue(body, new TypeReference<>() {});
            Object data = parsed.getOrDefault("data", List.of());
            List<Map<String, Object>> rows = data instanceof List<?> list
                    ? list.stream()
                    .filter(Map.class::isInstance)
                    .map(row -> (Map<String, Object>) row)
                    .toList()
                    : List.of();
            Object statistics = parsed.getOrDefault("statistics", Map.of());
            return AnalyticsQueryResponse.builder()
                    .executedSql(sql)
                    .rows(rows)
                    .statistics(statistics instanceof Map ? (Map<String, Object>) statistics : Map.of())
                    .build();
        } catch (Exception ex) {
            throw new IllegalArgumentException("Could not parse ClickHouse response: " + ex.getMessage());
        }
    }
}
