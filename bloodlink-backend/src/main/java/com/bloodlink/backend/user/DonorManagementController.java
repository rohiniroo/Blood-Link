package com.bloodlink.backend.user;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DonorManagementController {

    private final UserRepository userRepository;
    private final DonationRecordRepository donationRecordRepository;

    public DonorManagementController(
            UserRepository userRepository,
            DonationRecordRepository donationRecordRepository) {
        this.userRepository = userRepository;
        this.donationRecordRepository = donationRecordRepository;
    }

    @GetMapping("/api/donor/profile")
    @PreAuthorize("hasRole('DONOR')")
    @Transactional(readOnly = true)
    public DonorProfileResponse donorProfile() {
        return DonorProfileResponse.from(currentUser());
    }

    @PutMapping("/api/donor/profile")
    @PreAuthorize("hasRole('DONOR')")
    @Transactional
    public DonorProfileResponse updateDonorProfile(@Valid @RequestBody DonorProfileUpdateRequest request) {
        User user = currentUser();
        user.updateDonorProfile(request.fullName().trim(), request.phoneNumber().trim(), request.location().trim());
        return DonorProfileResponse.from(userRepository.save(user));
    }

    @PutMapping("/api/donor/availability")
    @PreAuthorize("hasRole('DONOR')")
    @Transactional
    public DonorProfileResponse updateAvailability(@Valid @RequestBody AvailabilityRequest request) {
        User user = currentUser();
        user.setAvailableForInvitations(request.available());
        return DonorProfileResponse.from(userRepository.save(user));
    }

    @PutMapping("/api/admin/donors/{userId}/blood-group")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL', 'BLOOD_BANK')")
    @Transactional
    public DonorProfileResponse setVerifiedBloodGroup(
            @PathVariable Long userId,
            @Valid @RequestBody BloodGroupRequest request) {
        User user = donorById(userId);
        user.setVerifiedBloodGroup(request.bloodGroup());
        return DonorProfileResponse.from(userRepository.save(user));
    }

    @GetMapping("/api/donor/donation-history")
    @PreAuthorize("hasRole('DONOR')")
    @Transactional(readOnly = true)
    public List<DonationHistoryItem> donationHistory() {
        User user = currentUser();
        return donationRecordRepository.findAllByDonor_UserIdOrderByDonationDateDesc(user.getUserId())
                .stream()
                .map(DonationHistoryItem::from)
                .toList();
    }

    @PostMapping("/api/admin/donors/{userId}/donation-history")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL', 'BLOOD_BANK')")
    @Transactional
    public DonationHistoryItem recordDonation(
            @PathVariable Long userId,
            @Valid @RequestBody DonationRecordRequest request) {
        User donor = donorById(userId);
        DonationRecord record = donationRecordRepository.save(new DonationRecord(donor, request.donationDate()));
        return DonationHistoryItem.from(record);
    }

    @GetMapping("/api/admin/donors/verification-status")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<DonorVerificationItem> donorVerificationStatuses() {
        return userRepository.findAllByRoleOrderByRegistrationDateDesc(UserRole.DONOR)
                .stream()
                .map(DonorVerificationItem::from)
                .toList();
    }

    @PutMapping("/api/admin/donors/{userId}/verification-status")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public DonorVerificationItem updateDonorVerificationStatus(
            @PathVariable Long userId,
            @Valid @RequestBody VerificationStatusRequest request) {
        User donor = donorById(userId);
        donor.setDonorVerificationStatus(request.status());
        return DonorVerificationItem.from(userRepository.save(donor));
    }

    private User currentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private User donorById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donor not found"));
        if (user.getRole() != UserRole.DONOR) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Donor not found");
        }
        return user;
    }

    public record DonorProfileUpdateRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Size(max = 30) String phoneNumber,
            @NotBlank @Size(max = 160) String location
    ) {
    }

    public record AvailabilityRequest(boolean available) {
    }

    public record BloodGroupRequest(
            @NotBlank
            @Pattern(regexp = "^(A|B|AB|O)[+-]$", message = "Blood group must be A+, A-, B+, B-, AB+, AB-, O+ or O-")
            String bloodGroup
    ) {
    }

    public record DonationRecordRequest(
            @NotNull @PastOrPresent LocalDate donationDate
    ) {
    }

    public record VerificationStatusRequest(
            @NotNull User.DonorVerificationStatus status
    ) {
    }

    public record DonorProfileResponse(
            Long userId,
            String fullName,
            String email,
            String phoneNumber,
            String location,
            String bloodGroup,
            boolean bloodGroupVerified,
            boolean availableForInvitations
    ) {
        static DonorProfileResponse from(User user) {
            return new DonorProfileResponse(
                    user.getUserId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getPhoneNumber(),
                    user.getLocation(),
                    user.getBloodGroup(),
                    user.isBloodGroupVerified(),
                    user.isAvailableForInvitations());
        }
    }

    public record DonationHistoryItem(Long donationId, LocalDate donationDate) {
        static DonationHistoryItem from(DonationRecord record) {
            return new DonationHistoryItem(record.getDonationId(), record.getDonationDate());
        }
    }

    public record DonorVerificationItem(
            Long userId,
            String fullName,
            String email,
            boolean contactVerified,
            User.DonorVerificationStatus status
    ) {
        static DonorVerificationItem from(User user) {
            return new DonorVerificationItem(
                    user.getUserId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.isContactVerified(),
                    user.getDonorVerificationStatus());
        }
    }
}