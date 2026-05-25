package com.trackercom.mainbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginChallengeResponse {

    private String challengeId;
    private String companyId;
    private String memberId;
    private String email;
    private boolean requiresTwoFactor;
    private boolean twoFactorSetupRequired;
    private String totpSecret;
    private String otpauthUri;
}
