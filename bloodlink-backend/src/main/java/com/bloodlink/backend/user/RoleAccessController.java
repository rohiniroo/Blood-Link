package com.bloodlink.backend.user;

import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/access")
public class RoleAccessController {

    @GetMapping("/donor")
    @PreAuthorize("hasRole('DONOR')")
    public Map<String, String> donorAccess() {
        return Map.of("message", "Donor access granted");
    }

    @GetMapping("/hospital")
    @PreAuthorize("hasRole('HOSPITAL')")
    public Map<String, String> hospitalAccess() {
        return Map.of("message", "Hospital access granted");
    }

    @GetMapping("/blood-bank")
    @PreAuthorize("hasRole('BLOOD_BANK')")
    public Map<String, String> bloodBankAccess() {
        return Map.of("message", "Blood Bank access granted");
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> adminAccess() {
        return Map.of("message", "Admin access granted");
    }
}
