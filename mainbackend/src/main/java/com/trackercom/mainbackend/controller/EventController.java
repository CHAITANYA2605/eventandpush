package com.trackercom.mainbackend.controller;

import com.trackercom.mainbackend.dto.ApiResponse;
import com.trackercom.mainbackend.dto.EventBatchRequest;
import com.trackercom.mainbackend.model.TrackedEvent;
import com.trackercom.mainbackend.service.EventTrackingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventTrackingService eventTrackingService;

    @PostMapping("/track")
    public ApiResponse<List<TrackedEvent>> track(
            @RequestHeader("Authorization") String authorization,
            @RequestBody @Valid EventBatchRequest request) {
        return ApiResponse.<List<TrackedEvent>>builder()
                .status("SUCCESS")
                .message("Events accepted")
                .data(eventTrackingService.ingest(authorization, request))
                .build();
    }
}
