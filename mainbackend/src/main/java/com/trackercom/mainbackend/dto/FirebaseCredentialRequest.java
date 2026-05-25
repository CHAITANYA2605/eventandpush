package com.trackercom.mainbackend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FirebaseCredentialRequest {

    @NotBlank
    private String serviceAccountJson;
}
