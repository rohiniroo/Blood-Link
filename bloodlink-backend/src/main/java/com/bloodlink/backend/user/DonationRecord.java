package com.bloodlink.backend.user;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "donation_records")
public class DonationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "donation_id")
    private Long donationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donor_user_id", nullable = false)
    private User donor;

    @Column(name = "donation_date", nullable = false)
    private LocalDate donationDate;

    protected DonationRecord() {
    }

    public DonationRecord(User donor, LocalDate donationDate) {
        this.donor = donor;
        this.donationDate = donationDate;
    }

    public Long getDonationId() {
        return donationId;
    }

    public User getDonor() {
        return donor;
    }

    public LocalDate getDonationDate() {
        return donationDate;
    }
}