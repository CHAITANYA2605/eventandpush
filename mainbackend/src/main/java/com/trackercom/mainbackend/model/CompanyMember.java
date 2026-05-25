package com.trackercom.mainbackend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(
        name = "company_members",
        uniqueConstraints = @UniqueConstraint(name = "company_email_unique", columnNames = {"company_id", "email"}),
        indexes = @Index(name = "company_members_company_idx", columnList = "company_id")
)
public class CompanyMember {

    @Id
    @UuidGenerator
    private String id;
    @Column(name = "company_id", nullable = false)
    private String companyId;
    private String name;
    private String email;
    @JsonIgnore
    @Column(name = "password_hash")
    private String passwordHash;
    @JsonIgnore
    @Column(name = "totp_secret")
    private String totpSecret;
    @JsonIgnore
    @Column(name = "two_word_phrase_hash")
    private String twoWordPhraseHash;
    @Column(name = "two_factor_enabled")
    private boolean twoFactorEnabled;
    @Enumerated(EnumType.STRING)
    private MemberRole role;
    private boolean active;
    private Instant invitedAt;
    private Instant joinedAt;
}
