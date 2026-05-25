package com.trackercom.tracking_processing_layer.Repo;

import com.trackercom.tracking_processing_layer.model.Input_Event;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


import java.util.List;


@Repository
public interface RawEventRepository extends MongoRepository<Input_Event, String> {
    List<Input_Event> findTop500ByProcessedFalse();
}
