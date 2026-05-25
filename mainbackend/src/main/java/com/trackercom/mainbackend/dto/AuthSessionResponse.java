package com.trackercom.mainbackend.dto;

import com.trackercom.mainbackend.model.Company;
import com.trackercom.mainbackend.model.CompanyMember;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthSessionResponse {

    private String token;
    private String tokenType;
    private Instant expiresAt;
    private Company company;
    private CompanyMember member;
}
