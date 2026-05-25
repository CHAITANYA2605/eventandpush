package com.trackercom.pushsdk_backend.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(basePackages = "com.trackercom.pushsdk_backend.repository")
@EnableMongoAuditing
public class MongoConfig {
}
