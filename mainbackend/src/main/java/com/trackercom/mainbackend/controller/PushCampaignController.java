package com.trackercom.mainbackend.controller;

import com.trackercom.mainbackend.dto.ApiResponse;
import com.trackercom.mainbackend.dto.CreateCampaignRequest;
import com.trackercom.mainbackend.model.PushCampaign;
import com.trackercom.mainbackend.service.CompanyService;
import com.trackercom.mainbackend.service.PushCampaignService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/companies/{companyId}/campaigns")
@RequiredArgsConstructor
public class PushCampaignController {

    private final CompanyService companyService;
    private final PushCampaignService pushCampaignService;

    @GetMapping
    public ApiResponse<List<PushCampaign>> list(@PathVariable String companyId) {
        companyService.getCompany(companyId);
        return ApiResponse.<List<PushCampaign>>builder()
                .status("SUCCESS")
                .message("Campaigns loaded")
                .data(pushCampaignService.list(companyId))
                .build();
    }

    @PostMapping
    public ApiResponse<PushCampaign> create(
            @PathVariable String companyId,
            @RequestBody @Valid CreateCampaignRequest request) {
        companyService.getCompany(companyId);
        return ApiResponse.<PushCampaign>builder()
                .status("SUCCESS")
                .message("Campaign created")
                .data(pushCampaignService.create(companyId, request))
                .build();
    }

    @PostMapping("/{campaignId}/send")
    public ApiResponse<PushCampaign> send(@PathVariable String companyId, @PathVariable String campaignId) {
        companyService.getCompany(companyId);
        return ApiResponse.<PushCampaign>builder()
                .status("SUCCESS")
                .message("Campaign sent")
                .data(pushCampaignService.sendNow(campaignId))
                .build();
    }
}
