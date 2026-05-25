package com.trackercom.mainbackend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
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
@Table(name = "auth_sessions", indexes = {
        @Index(name = "auth_sessions_token_idx", columnList = "token", unique = true),
        @Index(name = "auth_sessions_member_idx", columnList = "member_id")
})
public class AuthSession {

    @Id
    @UuidGenerator
    private String id;
    @Column(name = "member_id", nullable = false)
    private String memberId;
    @Column(name = "company_id", nullable = false)
    private String companyId;
    @Column(nullable = false, unique = true, columnDefinition = "text")
    private String token;
    private Instant createdAt;
    private Instant expiresAt;
}
