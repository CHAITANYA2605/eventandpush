package com.trackercom.mainbackend.repository;

import com.trackercom.mainbackend.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, String> {

    Optional<Subscription> findByCompanyId(String companyId);
}
