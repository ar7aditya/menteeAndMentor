package com.company.menteeportal.auth.service;

import com.company.menteeportal.auth.dto.*;
import com.company.menteeportal.common.exception.BadRequestException;
import com.company.menteeportal.common.exception.ResourceNotFoundException;
import com.company.menteeportal.common.exception.UnauthorizedException;
import com.company.menteeportal.config.JwtService;
import com.company.menteeportal.config.SecurityUser;
import com.company.menteeportal.user.dto.UserDto;
import com.company.menteeportal.user.entity.User;
import com.company.menteeportal.user.repository.UserRepository;
import com.company.menteeportal.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserService userService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            log.warn("Login failed for email: {}", request.getEmail());
            throw new UnauthorizedException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!user.isActive()) {
            throw new UnauthorizedException("Account is deactivated. Please contact administrator.");
        }

        String accessToken = jwtService.generateAccessToken(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getName()
        );
        String refreshToken = jwtService.generateRefreshToken(user.getId(), user.getEmail());

        UserDto userDto = userService.mapToUserDto(user);

        log.info("User logged in successfully: {}", user.getEmail());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getAccessTokenExpiration() / 1000)  // Convert to seconds
                .user(userDto)
                .build();
    }

    @Transactional(readOnly = true)
    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!jwtService.isTokenValid(refreshToken)) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }

        if (!jwtService.isRefreshToken(refreshToken)) {
            throw new UnauthorizedException("Invalid token type");
        }

        String email = jwtService.extractUsername(refreshToken);
        UUID userId = jwtService.extractUserId(refreshToken);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        if (!user.isActive()) {
            throw new UnauthorizedException("Account is deactivated");
        }

        String newAccessToken = jwtService.generateAccessToken(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getName()
        );
        String newRefreshToken = jwtService.generateRefreshToken(user.getId(), user.getEmail());

        log.info("Token refreshed for user: {}", email);

        return RefreshTokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(jwtService.getAccessTokenExpiration() / 1000)
                .build();
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail()).orElse(null);
        
        // Always return success to prevent email enumeration
        if (user == null) {
            log.warn("Forgot password requested for non-existent email: {}", request.getEmail());
            return;
        }

        // TODO: Generate password reset token and send email
        // For now, just log the request
        log.info("Password reset requested for user: {}", request.getEmail());
        
        // In production:
        // 1. Generate a secure random token
        // 2. Store the token with expiration in DB
        // 3. Send email with reset link containing the token
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        // TODO: Implement token validation and password reset
        // For now, this is a placeholder
        
        // In production:
        // 1. Validate the reset token
        // 2. Check if token is expired
        // 3. Find user by token
        // 4. Update password
        // 5. Invalidate the token
        
        throw new BadRequestException("Password reset feature is not yet implemented");
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Not authenticated");
        }

        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        User user = userRepository.findById(securityUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", securityUser.getId()));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("Password changed for user: {}", user.getEmail());
    }

    @Transactional(readOnly = true)
    public UserDto getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Not authenticated");
        }

        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        User user = userRepository.findById(securityUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", securityUser.getId()));

        return userService.mapToUserDto(user);
    }
}
