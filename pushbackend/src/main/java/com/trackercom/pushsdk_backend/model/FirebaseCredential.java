package com.trackercom.pushsdk_backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "firebase_credentials")
public class FirebaseCredential {

    @Id
    private String id;
    @Indexed(unique = true)
    private String companyId;
    private String projectId;
    private String clientEmail;
    private String serviceAccountJson;
    private boolean active;
    private long createdAt;
    private long updatedAt;
}
