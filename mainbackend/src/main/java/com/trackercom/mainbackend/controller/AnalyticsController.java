package com.trackercom.mainbackend.controller;

import com.trackercom.mainbackend.dto.AnalyticsQueryRequest;
import com.trackercom.mainbackend.dto.AnalyticsQueryResponse;
import com.trackercom.mainbackend.dto.ApiResponse;
import com.trackercom.mainbackend.service.AnalyticsQueryService;
import com.trackercom.mainbackend.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/companies/{companyId}/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final CompanyService companyService;
    private final AnalyticsQueryService analyticsQueryService;

    @PostMapping("/query")
    public ApiResponse<AnalyticsQueryResponse> query(
            @PathVariable String companyId,
            @RequestBody @Valid AnalyticsQueryRequest request) {
        companyService.getCompany(companyId);
        return ApiResponse.<AnalyticsQueryResponse>builder()
                .status("SUCCESS")
                .message("Analytics query executed")
                .data(analyticsQueryService.run(companyId, request))
                .build();
    }
}
