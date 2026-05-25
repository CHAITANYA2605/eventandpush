package com.trackercom.mainbackend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "tracker")
public class TrackerProperties {

    private int trialDays = 14;
    private String jwtSecret = "change-this-local-development-secret-at-least-32-characters";
    private String jwtIssuer = "EngageOS";
    private long jwtTtlHours = 12;
    private String ingestionServiceUrl = "http://localhost:8083";
    private String pushServiceUrl = "http://localhost:8082";
    private String clickhouseUrl = "http://localhost:8123";
    private String clickhouseDatabase = "default";
    private String clickhouseUsername = "default";
    private String clickhousePassword = "abcd";
    private String sharedOperationalDatabase = "event_engagement";
    private String financeAnalyticsDatabasePrefix = "finance_company_";
}
