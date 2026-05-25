package com.trackercom.pushsdk_backend.repository;

import com.trackercom.pushsdk_backend.model.FirebaseCredential;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface FirebaseCredentialRepository extends MongoRepository<FirebaseCredential, String> {

    Optional<FirebaseCredential> findByCompanyIdAndActiveTrue(String companyId);

    Optional<FirebaseCredential> findByCompanyId(String companyId);
}
