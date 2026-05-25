package com.trackercom.mainbackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AuthSignupRequest {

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
    @Size(min = 8, message = "Password must be at least 8 characters")
    @NotBlank
    private String password;
}
