package com.trackercom.mainbackend.repository;

import com.trackercom.mainbackend.model.CompanyMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyMemberRepository extends JpaRepository<CompanyMember, String> {

    List<CompanyMember> findByCompanyId(String companyId);

    long countByCompanyIdAndActiveTrue(String companyId);

    Optional<CompanyMember> findByCompanyIdAndEmail(String companyId, String email);

    Optional<CompanyMember> findFirstByEmailIgnoreCaseAndActiveTrue(String email);
}
