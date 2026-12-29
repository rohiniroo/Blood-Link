package com.bloodlink.backend.user;

import java.util.Map;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class UserRegistrationController {

    private final UserRegistrationService registrationService;
    private final SecurityContextRepository securityContextRepository;

    public UserRegistrationController(
            UserRegistrationService registrationService,
            SecurityContextRepository securityContextRepository) {
        this.registrationService = registrationService;
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return registrationService.register(request);
    }

    @PostMapping("/login")
    public UserResponse login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse) {
        UserResponse profile = registrationService.login(request);

        UserDetails principal = org.springframework.security.core.userdetails.User.withUsername(profile.email())
                .password("")
                .roles(profile.role().name())
                .build();
        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        principal, null, principal.getAuthorities());

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, servletRequest, servletResponse);

        return profile;
    }

    @PostMapping("/forgot-password")
    public Map<String, Object> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return registrationService.forgotPassword(request);
    }

    @PostMapping("/reset-password")
    public Map<String, String> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return registrationService.resetPassword(request);
    }

    @PostMapping("/verify-contact")
    public UserResponse verifyContact(@Valid @RequestBody VerifyContactRequest request) {
        return registrationService.verifyContact(request);
    }

    @GetMapping("/me")
    public UserResponse currentUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return registrationService.getProfile(authentication.getName());
    }

    @PutMapping("/me")
    public UserResponse updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return registrationService.updateProfile(authentication.getName(), request);
    }
}
