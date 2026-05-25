package com.trackercom.mainbackend.repository;

import com.trackercom.mainbackend.model.TrackedEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;

public interface TrackedEventRepository extends MongoRepository<TrackedEvent, String> {

    long countByCompanyIdAndReceivedAtBetween(String companyId, Instant start, Instant end);
}
