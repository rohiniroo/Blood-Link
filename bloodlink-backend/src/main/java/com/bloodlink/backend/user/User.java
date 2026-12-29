package com.bloodlink.backend.user;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "phone_number", nullable = false, length = 30)
    private String phoneNumber;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserRole role;

    @Column(name = "language_id")
    private Long languageId;

    @Column(name = "registration_date", nullable = false)
    private LocalDateTime registrationDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 30)
    private AccountStatus accountStatus;

    @Column(name = "contact_verified", nullable = false)
    private boolean contactVerified;

    @Column(name = "verification_code_hash", length = 100)
    private String verificationCodeHash;

    @Column(name = "verification_code_expires_at")
    private LocalDateTime verificationCodeExpiresAt;

    @Column(name = "password_reset_code_hash", length = 100)
    private String passwordResetCodeHash;

    @Column(name = "password_reset_expires_at")
    private LocalDateTime passwordResetExpiresAt;

    @Column(name = "blood_group", length = 3)
    private String bloodGroup;

    @Column(name = "blood_group_verified")
    private Boolean bloodGroupVerified = false;

    @Column(length = 160)
    private String location;

    @Column(name = "available_for_invitations")
    private Boolean availableForInvitations = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "donor_verification_status", length = 20)
    private DonorVerificationStatus donorVerificationStatus;

    protected User() {
    }

    public User(String fullName, String email, String phoneNumber, String passwordHash) {
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.passwordHash = passwordHash;
        this.role = UserRole.DONOR;
        this.registrationDate = LocalDateTime.now();
        this.accountStatus = AccountStatus.INACTIVE;
        this.contactVerified = false;
        this.donorVerificationStatus = DonorVerificationStatus.PENDING;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public Long getLanguageId() {
        return languageId;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public boolean isContactVerified() {
        return contactVerified;
    }

    public String getVerificationCodeHash() {
        return verificationCodeHash;
    }

    public LocalDateTime getVerificationCodeExpiresAt() {
        return verificationCodeExpiresAt;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public boolean isBloodGroupVerified() {
        return Boolean.TRUE.equals(bloodGroupVerified);
    }

    public String getLocation() {
        return location;
    }

    public boolean isAvailableForInvitations() {
        return Boolean.TRUE.equals(availableForInvitations);
    }

    public DonorVerificationStatus getDonorVerificationStatus() {
        return donorVerificationStatus == null ? DonorVerificationStatus.PENDING : donorVerificationStatus;
    }
    public String getPasswordResetCodeHash() {
        return passwordResetCodeHash;
    }

    public LocalDateTime getPasswordResetExpiresAt() {
        return passwordResetExpiresAt;
    }

    public void setVerificationCodeHash(String verificationCodeHash) {
        this.verificationCodeHash = verificationCodeHash;
    }

    public void setVerificationCodeExpiresAt(LocalDateTime verificationCodeExpiresAt) {
        this.verificationCodeExpiresAt = verificationCodeExpiresAt;
    }

    public void markContactVerified() {
        this.contactVerified = true;
        this.verificationCodeHash = null;
        this.verificationCodeExpiresAt = null;
        this.accountStatus = AccountStatus.ACTIVE;
    }

    public void setPasswordReset(String passwordResetCodeHash, LocalDateTime passwordResetExpiresAt) {
        this.passwordResetCodeHash = passwordResetCodeHash;
        this.passwordResetExpiresAt = passwordResetExpiresAt;
    }

    public void updatePassword(String passwordHash) {
        this.passwordHash = passwordHash;
        this.passwordResetCodeHash = null;
        this.passwordResetExpiresAt = null;
    }

    public void updateProfile(String fullName, String phoneNumber) {
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
    }


    public void updateDonorProfile(String fullName, String phoneNumber, String location) {
        updateProfile(fullName, phoneNumber);
        this.location = location;
    }

    public void setAvailableForInvitations(boolean availableForInvitations) {
        this.availableForInvitations = availableForInvitations;
    }

    public void setVerifiedBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
        this.bloodGroupVerified = true;
    }

    public void setDonorVerificationStatus(DonorVerificationStatus status) {
        this.donorVerificationStatus = status;
    }

    public enum DonorVerificationStatus {
        PENDING,
        VERIFIED,
        REJECTED
    }
}
