package com.trackercom.mainbackend.controller;

import com.trackercom.mainbackend.dto.ApiResponse;
import com.trackercom.mainbackend.dto.CheckoutRequest;
import com.trackercom.mainbackend.dto.UsageSummary;
import com.trackercom.mainbackend.model.Plan;
import com.trackercom.mainbackend.model.Subscription;
import com.trackercom.mainbackend.service.BillingService;
import com.trackercom.mainbackend.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/billing")
@RequiredArgsConstructor
public class BillingController {

    private final BillingService billingService;
    private final CompanyService companyService;

    @GetMapping("/plans")
    public ApiResponse<List<Plan>> plans() {
        return ApiResponse.<List<Plan>>builder()
                .status("SUCCESS")
                .message("Plans loaded")
                .data(billingService.activePlans())
                .build();
    }

    @GetMapping("/companies/{companyId}/usage")
    public ApiResponse<UsageSummary> usage(@PathVariable String companyId) {
        companyService.getCompany(companyId);
        return ApiResponse.<UsageSummary>builder()
                .status("SUCCESS")
                .message("Usage loaded")
                .data(billingService.usage(companyId))
                .build();
    }

    @PostMapping("/companies/{companyId}/checkout")
    public ApiResponse<Map<String, String>> checkout(
            @PathVariable String companyId,
            @RequestBody @Valid CheckoutRequest request) {
        companyService.getCompany(companyId);
        return ApiResponse.<Map<String, String>>builder()
                .status("SUCCESS")
                .message("Checkout created")
                .data(billingService.createCheckout(companyId, request))
                .build();
    }

    @PostMapping("/companies/{companyId}/activate")
    public ApiResponse<Subscription> activate(@PathVariable String companyId, @RequestParam String planId) {
        companyService.getCompany(companyId);
        return ApiResponse.<Subscription>builder()
                .status("SUCCESS")
                .message("Subscription activated")
                .data(billingService.activate(companyId, planId))
                .build();
    }
}
