package com.trackercom.mainbackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateCompanyRequest {

    @NotBlank
    private String companyName;
    private String website;
    private String industry;
    private boolean financeCompany;
    @NotBlank
    private String ownerName;
    @Email
    @NotBlank
    private String ownerEmail;
    private String ownerPassword;
}
