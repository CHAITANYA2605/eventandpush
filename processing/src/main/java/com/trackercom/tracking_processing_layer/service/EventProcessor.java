package com.trackercom.tracking_processing_layer.service;
import com.trackercom.tracking_processing_layer.model.*;
import org.springframework.stereotype.Service;


import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


@Service
public class EventProcessor {


    public ProcessedEvent enrich(Input_Event raw) {
        ProcessedEvent p = new ProcessedEvent();


        p.setId(UUID.randomUUID().toString());
        p.setAppId(raw.getAppId());
        p.setAnalyticsDatabase(raw.getAnalyticsDatabase());
        p.setUserId(raw.getUserId());
        p.setDeviceId(raw.getDeviceId());
        p.setEventName(raw.getEventName());


        Map<String, Object> props = new HashMap<>();
        if (raw.getProperties() != null) props.putAll(raw.getProperties());


        p.setProperties(props);


        Map<String, Object> derived = new HashMap<>();
        derived.put("day_of_week", Instant.now().atZone(java.time.ZoneOffset.UTC).getDayOfWeek().name());
        derived.put("is_realtime_processed", true);
        p.setDerived(derived);


        Map<String, Object> device = new HashMap<>();
        if (raw.getDeviceInfo() != null) {
            device.put("platform", raw.getDeviceInfo().get("platform"));
            device.put("os_version", raw.getDeviceInfo().get("os_version"));
            device.put("model", raw.getDeviceInfo().get("model"));
            device.put("locale", raw.getDeviceInfo().get("locale"));
        }
        p.setDevice(device);


        p.setIngestedAt(raw.getIngestedAt());
        p.setProcessedAt(Instant.now());


        if (raw.getProperties() != null && raw.getProperties().get("session_id") != null) {
            p.setSessionId(raw.getProperties().get("session_id").toString());
        }


        return p;
    }
}
