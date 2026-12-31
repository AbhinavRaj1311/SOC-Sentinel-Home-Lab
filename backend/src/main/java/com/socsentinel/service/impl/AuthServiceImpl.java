package com.socsentinel.service.impl;

import com.socsentinel.dto.auth.ChangePasswordRequest;
import com.socsentinel.dto.auth.LoginRequest;
import com.socsentinel.dto.auth.LoginResponse;
import com.socsentinel.dto.auth.UpdateProfileRequest;
import com.socsentinel.dto.user.UserResponse;
import com.socsentinel.entity.User;
import com.socsentinel.entity.enums.AuditResult;
import com.socsentinel.exception.BadRequestException;
import com.socsentinel.exception.ConflictException;
import com.socsentinel.mapper.UserMapper;
import com.socsentinel.repository.UserRepository;
import com.socsentinel.security.CurrentUserProvider;
import com.socsentinel.security.JwtService;
import com.socsentinel.security.TokenBlacklistService;
import com.socsentinel.service.AuditLogService;
import com.socsentinel.service.AuthService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;
    private final CurrentUserProvider currentUserProvider;
    private final AuditLogService auditLogService;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           TokenBlacklistService tokenBlacklistService,
                           CurrentUserProvider currentUserProvider,
                           AuditLogService auditLogService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenBlacklistService = tokenBlacklistService;
        this.currentUserProvider = currentUserProvider;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(noRollbackFor = AuthenticationException.class)
    public LoginResponse login(LoginRequest request, String clientIp) {
        String username = request.username().trim();
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, request.password())
            );
        } catch (AuthenticationException ex) {
            User attempted = userRepository.findByUsername(username).orElse(null);
            auditLogService.record(
                    attempted,
                    username,
                    "LOGIN_FAILURE",
                    "AUTH",
                    attempted != null ? String.valueOf(attempted.getId()) : null,
                    AuditResult.FAILURE,
                    clientIp,
                    Map.of("reason", ex.getClass().getSimpleName())
            );
            throw ex;
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("Authenticated user record not found."));

        user.setLastLoginAt(Instant.now());
        user.setLastLoginIp(clientIp);
        userRepository.save(user);

        List<String> roleNames = user.getRoles().stream()
                .map(r -> r.getName().name())
                .sorted()
                .toList();

        String token = jwtService.generateToken(user.getUsername(), roleNames);

        auditLogService.record(
                user,
                user.getUsername(),
                "LOGIN_SUCCESS",
                "AUTH",
                String.valueOf(user.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("roles", roleNames)
        );

        return new LoginResponse(token, "Bearer", jwtService.getExpirationMs(), UserMapper.toResponse(user));
    }

    @Override
    @Transactional
    public void logout(String authorizationHeader, String clientIp) {
        User current = currentUserProvider.getCurrentUser();
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7).trim();
            try {
                Claims claims = jwtService.parseAndValidate(token);
                tokenBlacklistService.revoke(
                        jwtService.extractTokenId(claims),
                        jwtService.extractExpiration(claims)
                );
            } catch (JwtException | IllegalArgumentException ignored) {
                // Token already invalid/expired; nothing extra to revoke.
            }
        }
        auditLogService.record(
                current,
                current.getUsername(),
                "LOGOUT",
                "AUTH",
                String.valueOf(current.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        return UserMapper.toResponse(currentUserProvider.getCurrentUser());
    }

    @Override
    @Transactional
    public UserResponse updateProfile(UpdateProfileRequest request, String clientIp) {
        User current = currentUserProvider.getCurrentUser();
        String normalizedEmail = request.email().trim().toLowerCase();

        if (!current.getEmail().equalsIgnoreCase(normalizedEmail)
                && userRepository.existsByEmail(normalizedEmail)) {
            throw new ConflictException("Email address is already in use.");
        }

        current.setFullName(request.fullName().trim());
        current.setEmail(normalizedEmail);
        current.setJobTitle(request.jobTitle() != null ? request.jobTitle().trim() : null);
        userRepository.save(current);

        auditLogService.record(
                current,
                current.getUsername(),
                "PROFILE_UPDATED",
                "USER",
                String.valueOf(current.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("email", normalizedEmail)
        );
        return UserMapper.toResponse(current);
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request, String clientIp) {
        User current = currentUserProvider.getCurrentUser();
        if (!passwordEncoder.matches(request.currentPassword(), current.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect.");
        }
        current.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(current);

        auditLogService.record(
                current,
                current.getUsername(),
                "PASSWORD_CHANGED",
                "USER",
                String.valueOf(current.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of()
        );
    }
}
