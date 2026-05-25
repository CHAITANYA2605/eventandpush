package com.trackercom.tracking_processing_layer.Repo;

import com.trackercom.tracking_processing_layer.model.UserProfile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProfileRepository extends MongoRepository<UserProfile, String> {
}

