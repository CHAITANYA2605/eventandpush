package com.trackercom.mainbackend.repository;

import com.trackercom.mainbackend.model.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApiKeyRepository extends JpaRepository<ApiKey, String> {

    Optional<ApiKey> findByKeyAndActiveTrue(String key);

    List<ApiKey> findByCompanyId(String companyId);
}
