package com.bloodlink.backend.user;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserRegistrationService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.email());

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        String verificationCode = newCode();
        User user = new User(
                request.fullName().trim(),
                normalizedEmail,
                request.phoneNumber().trim(),
                passwordEncoder.encode(request.password())
        );
        user.setVerificationCodeHash(passwordEncoder.encode(verificationCode));
        user.setVerificationCodeExpiresAt(LocalDateTime.now().plusMinutes(10));

        User savedUser = userRepository.save(user);
        return UserResponse.from(savedUser, verificationCode);
    }

    @Transactional(readOnly = true)
    public UserResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is not active");
        }

        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getProfile(String email) {
        User user = userRepository.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateProfile(String email, ProfileUpdateRequest request) {
        User user = userRepository.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        user.updateProfile(request.fullName().trim(), request.phoneNumber().trim());
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public Map<String, Object> forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null);

        if (user == null || user.getAccountStatus() != AccountStatus.ACTIVE) {
            return Map.of("message", "If the account is active, a reset code has been created");
        }

        String resetCode = newCode();
        user.setPasswordReset(
                passwordEncoder.encode(resetCode),
                LocalDateTime.now().plusMinutes(10)
        );
        userRepository.save(user);

        return Map.of(
                "message", "Temporary reset code created for Postman testing",
                "email", normalizedEmail,
                "resetCode", resetCode,
                "expiresInMinutes", 10
        );
    }

    @Transactional
    public Map<String, String> resetPassword(ResetPasswordRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reset code is invalid or expired"));

        if (user.getPasswordResetExpiresAt() == null
                || user.getPasswordResetExpiresAt().isBefore(LocalDateTime.now())
                || user.getPasswordResetCodeHash() == null
                || !passwordEncoder.matches(request.resetCode(), user.getPasswordResetCodeHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reset code is invalid or expired");
        }

        user.updatePassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        return Map.of("message", "Password reset successfully");
    }

    @Transactional
    public UserResponse verifyContact(VerifyContactRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        if (user.isContactVerified()) {
            return UserResponse.from(user);
        }

        if (user.getVerificationCodeExpiresAt() == null
                || user.getVerificationCodeExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.GONE, "Verification code has expired");
        }

        if (user.getVerificationCodeHash() == null
                || !passwordEncoder.matches(request.verificationCode(), user.getVerificationCodeHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Verification code is incorrect");
        }

        user.markContactVerified();
        return UserResponse.from(userRepository.save(user));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String newCode() {
        return String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
    }
}
