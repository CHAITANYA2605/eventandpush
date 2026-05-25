package com.trackercom.mainbackend.controller;

import com.trackercom.mainbackend.dto.*;
import com.trackercom.mainbackend.model.ApiKey;
import com.trackercom.mainbackend.model.Company;
import com.trackercom.mainbackend.model.CompanyMember;
import com.trackercom.mainbackend.service.ApiKeyService;
import com.trackercom.mainbackend.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;
    private final ApiKeyService apiKeyService;

    @PostMapping
    public ApiResponse<CompanyOnboardingResponse> create(@RequestBody @Valid CreateCompanyRequest request) {
        return ApiResponse.<CompanyOnboardingResponse>builder()
                .status("SUCCESS")
                .message("Company created with free trial")
                .data(companyService.onboard(request))
                .build();
    }

    @GetMapping("/{companyId}")
    public ApiResponse<Company> get(@PathVariable String companyId) {
        return ApiResponse.<Company>builder()
                .status("SUCCESS")
                .message("Company loaded")
                .data(companyService.ensureAppId(companyId))
                .build();
    }

    @PostMapping("/{companyId}/app-id/regenerate")
    public ApiResponse<Company> regenerateAppId(@PathVariable String companyId) {
        return ApiResponse.<Company>builder()
                .status("SUCCESS")
                .message("App ID regenerated")
                .data(companyService.regenerateAppId(companyId))
                .build();
    }

    @PostMapping("/{companyId}/app-id")
    public ApiResponse<Company> rotateAppId(@PathVariable String companyId) {
        return regenerateAppId(companyId);
    }

    @GetMapping("/{companyId}/members")
    public ApiResponse<List<CompanyMember>> members(@PathVariable String companyId) {
        return ApiResponse.<List<CompanyMember>>builder()
                .status("SUCCESS")
                .message("Members loaded")
                .data(companyService.members(companyId))
                .build();
    }

    @PostMapping("/{companyId}/members")
    public ApiResponse<CompanyMember> addMember(
            @PathVariable String companyId,
            @RequestBody @Valid AddMemberRequest request) {
        return ApiResponse.<CompanyMember>builder()
                .status("SUCCESS")
                .message("Member invited")
                .data(companyService.addMember(companyId, request))
                .build();
    }

    @GetMapping("/{companyId}/api-keys")
    public ApiResponse<List<ApiKey>> apiKeys(@PathVariable String companyId) {
        return ApiResponse.<List<ApiKey>>builder()
                .status("SUCCESS")
                .message("API keys loaded")
                .data(apiKeyService.list(companyId))
                .build();
    }

    @PostMapping("/{companyId}/api-keys")
    public ApiResponse<ApiKey> createApiKey(
            @PathVariable String companyId,
            @RequestBody @Valid CreateApiKeyRequest request) {
        companyService.getCompany(companyId);
        return ApiResponse.<ApiKey>builder()
                .status("SUCCESS")
                .message("API key created")
                .data(apiKeyService.create(companyId, request.getName()))
                .build();
    }
}
