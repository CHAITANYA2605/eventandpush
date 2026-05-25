package com.trackercom.tracking_processing_layer.service;

import com.trackercom.tracking_processing_layer.Repo.UserProfileRepository;
import com.trackercom.tracking_processing_layer.model.Input_Event;
import com.trackercom.tracking_processing_layer.model.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.time.Instant;
import java.util.HashMap;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class UserProfileService {


    private final UserProfileRepository repo;


    public void upsertFromRawEvent(Input_Event raw) {
        if (raw.getUserId() == null) return;


        UserProfile profile = repo.findById(raw.getUserId()).orElseGet(() -> {
            UserProfile u = new UserProfile();
            u.setUserId(raw.getUserId());
            u.setCreatedAt(Instant.now());
            u.setTotalEvents(0);
            u.setAttributes(new HashMap<>());
            return u;
        });


        profile.setLastSeen(Instant.now());
        profile.setLastDevice(raw.getDeviceInfo());
        profile.setTotalEvents(profile.getTotalEvents() + 1);


        if (raw.getDeviceInfo() != null && raw.getDeviceInfo().get("locale") != null) {
            profile.getAttributes().put("locale", raw.getDeviceInfo().get("locale"));
        }


        repo.save(profile);
    }
}
