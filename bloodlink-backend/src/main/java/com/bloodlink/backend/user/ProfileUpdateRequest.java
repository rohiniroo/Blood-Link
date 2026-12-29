package com.bloodlink.backend.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 120, message = "Full name must be 120 characters or fewer")
        String fullName,

        @NotBlank(message = "Phone number is required")
        @Size(max = 30, message = "Phone number must be 30 characters or fewer")
        String phoneNumber
) {
}
