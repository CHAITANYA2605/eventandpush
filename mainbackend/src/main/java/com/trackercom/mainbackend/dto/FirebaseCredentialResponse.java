package com.trackercom.mainbackend.dto;

import lombok.Data;

@Data
public class FirebaseCredentialResponse {

    private String companyId;
    private String projectId;
    private String clientEmail;
    private boolean active;
    private long updatedAt;
}
