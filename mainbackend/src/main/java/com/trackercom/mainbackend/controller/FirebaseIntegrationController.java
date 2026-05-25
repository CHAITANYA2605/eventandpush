package com.trackercom.mainbackend.controller;

import com.trackercom.mainbackend.dto.ApiResponse;
import com.trackercom.mainbackend.dto.FirebaseCredentialRequest;
import com.trackercom.mainbackend.service.CompanyService;
import com.trackercom.mainbackend.service.FirebaseIntegrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/companies/{companyId}/integrations/firebase")
@RequiredArgsConstructor
public class FirebaseIntegrationController {

    private final CompanyService companyService;
    private final FirebaseIntegrationService firebaseIntegrationService;

    @PostMapping
    public ApiResponse<Object> save(@PathVariable String companyId, @RequestBody @Valid FirebaseCredentialRequest request) {
        companyService.getCompany(companyId);
        return ApiResponse.builder()
                .status("SUCCESS")
                .message("Firebase credentials saved")
                .data(firebaseIntegrationService.save(companyId, request))
                .build();
    }

    @GetMapping
    public ApiResponse<Object> get(@PathVariable String companyId) {
        companyService.getCompany(companyId);
        return ApiResponse.builder()
                .status("SUCCESS")
                .message("Firebase credentials loaded")
                .data(firebaseIntegrationService.get(companyId))
                .build();
    }
}
