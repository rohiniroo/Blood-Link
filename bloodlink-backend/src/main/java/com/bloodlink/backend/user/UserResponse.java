package com.bloodlink.backend.user;

import java.time.LocalDateTime;

public record UserResponse(
        Long userId,
        String fullName,
        String email,
        String phoneNumber,
        UserRole role,
        LocalDateTime registrationDate,
        AccountStatus accountStatus,
        boolean contactVerified,
        String verificationCode
) {
    public static UserResponse from(User user, String verificationCode) {
        return new UserResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getRegistrationDate(),
                user.getAccountStatus(),
                user.isContactVerified(),
                verificationCode
        );
    }

    public static UserResponse from(User user) {
        return from(user, null);
    }
}
