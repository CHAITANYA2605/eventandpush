package com.trackercom.mainbackend.dto;

public record AuthPrincipal(
        String memberId,
        String companyId,
        String email,
        String role
) {
}
