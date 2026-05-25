package com.trackercom.pushsdk_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FirebaseCredentialRequest {

    @NotBlank
    private String companyId;
    @NotBlank
    private String serviceAccountJson;
}
