package com.trackercom.mainbackend.dto;

import com.trackercom.mainbackend.model.ApiKey;
import com.trackercom.mainbackend.model.Company;
import com.trackercom.mainbackend.model.CompanyMember;
import com.trackercom.mainbackend.model.Subscription;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyOnboardingResponse {

    private Company company;
    private CompanyMember owner;
    private Subscription subscription;
    private ApiKey apiKey;
}
