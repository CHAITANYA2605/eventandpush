package com.trackercom.mainbackend.dto;

import com.trackercom.mainbackend.model.MemberRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddMemberRequest {

    @NotBlank
    private String name;
    @Email
    @NotBlank
    private String email;
    @NotNull
    private MemberRole role;
}
