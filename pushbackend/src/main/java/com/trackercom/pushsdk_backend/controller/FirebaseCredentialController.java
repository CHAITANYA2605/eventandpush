package com.trackercom.pushsdk_backend.controller;

import com.trackercom.pushsdk_backend.dto.ApiResponse;
import com.trackercom.pushsdk_backend.dto.FirebaseCredentialRequest;
import com.trackercom.pushsdk_backend.dto.FirebaseCredentialResponse;
import com.trackercom.pushsdk_backend.service.FirebaseCredentialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/firebase/credentials")
@RequiredArgsConstructor
public class FirebaseCredentialController {

    private final FirebaseCredentialService firebaseCredentialService;

    @PostMapping
    public ApiResponse<FirebaseCredentialResponse> save(@RequestBody @Valid FirebaseCredentialRequest request) {
        return ApiResponse.<FirebaseCredentialResponse>builder()
                .success(true)
                .message("Firebase credentials saved")
                .data(firebaseCredentialService.save(request))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @GetMapping("/{companyId}")
    public ApiResponse<FirebaseCredentialResponse> get(@PathVariable String companyId) {
        return ApiResponse.<FirebaseCredentialResponse>builder()
                .success(true)
                .message("Firebase credentials loaded")
                .data(firebaseCredentialService.get(companyId).orElse(null))
                .timestamp(System.currentTimeMillis())
                .build();
    }
}
