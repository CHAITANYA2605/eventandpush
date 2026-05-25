package com.trackercom.mainbackend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyTotpRequest {

    @NotBlank
    private String challengeId;
    @NotBlank
    private String code;
    private String twoWordPhrase;
}
