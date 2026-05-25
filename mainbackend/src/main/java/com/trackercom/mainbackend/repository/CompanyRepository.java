package com.trackercom.mainbackend.repository;

import com.trackercom.mainbackend.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, String> {

    Optional<Company> findBySlug(String slug);

    Optional<Company> findByAppId(String appId);
}
