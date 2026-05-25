package com.trackercom.mainbackend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "api_keys", indexes = {
        @Index(name = "api_keys_company_idx", columnList = "company_id"),
        @Index(name = "api_keys_key_idx", columnList = "api_key", unique = true)
})
public class ApiKey {

    @Id
    @UuidGenerator
    private String id;
    @Column(name = "company_id", nullable = false)
    private String companyId;
    private String name;
    @Column(name = "api_key", nullable = false, unique = true, length = 160)
    private String key;
    private boolean active;
    private Instant createdAt;
    private Instant lastUsedAt;
}
