package com.bloodlink.backend.user;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DonationRecordRepository extends JpaRepository<DonationRecord, Long> {
    List<DonationRecord> findAllByDonor_UserIdOrderByDonationDateDesc(Long donorUserId);
}