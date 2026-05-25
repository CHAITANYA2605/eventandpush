package com.trackercom.mainbackend.repository;

import com.trackercom.mainbackend.model.PushCampaign;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PushCampaignRepository extends MongoRepository<PushCampaign, String> {

    List<PushCampaign> findByCompanyIdOrderByCreatedAtDesc(String companyId);
}
