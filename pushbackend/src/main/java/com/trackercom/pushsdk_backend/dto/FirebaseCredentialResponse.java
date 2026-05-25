package com.trackercom.pushsdk_backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FirebaseCredentialResponse {

    private String companyId;
    private String projectId;
    private String clientEmail;
    private boolean active;
    private long updatedAt;
}
