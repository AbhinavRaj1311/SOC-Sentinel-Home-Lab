package com.socsentinel.service.impl;

import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.user.CreateUserRequest;
import com.socsentinel.dto.user.UpdateUserRequest;
import com.socsentinel.dto.user.UserResponse;
import com.socsentinel.entity.Role;
import com.socsentinel.entity.User;
import com.socsentinel.entity.enums.AuditResult;
import com.socsentinel.entity.enums.RoleName;
import com.socsentinel.exception.BadRequestException;
import com.socsentinel.exception.ConflictException;
import com.socsentinel.exception.ResourceNotFoundException;
import com.socsentinel.mapper.UserMapper;
import com.socsentinel.repository.RoleRepository;
import com.socsentinel.repository.UserRepository;
import com.socsentinel.security.CurrentUserProvider;
import com.socsentinel.service.AuditLogService;
import com.socsentinel.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserProvider currentUserProvider;
    private final AuditLogService auditLogService;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder,
                           CurrentUserProvider currentUserProvider,
                           AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserProvider = currentUserProvider;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> listUsers(String search, Boolean active, Pageable pageable) {
        Page<User> all = userRepository.findAll(pageable);
        String needle = (search != null) ? search.trim().toLowerCase() : "";

        if (needle.isEmpty() && active == null) {
            return PageResponse.from(all.map(UserMapper::toResponse));
        }

        List<UserResponse> filtered = all.getContent().stream()
                .filter(u -> active == null || u.isActive() == active)
                .filter(u -> needle.isEmpty()
                        || u.getUsername().toLowerCase().contains(needle)
                        || u.getFullName().toLowerCase().contains(needle)
                        || u.getEmail().toLowerCase().contains(needle))
                .map(UserMapper::toResponse)
                .toList();

        return PageResponse.from(new PageImpl<>(filtered, pageable, filtered.size()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> listActiveAnalysts() {
        return userRepository.findAll().stream()
                .filter(User::isActive)
                .sorted(Comparator.comparing(User::getFullName))
                .map(UserMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return UserMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request, String clientIp) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Username already exists: " + username);
        }
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email already exists: " + email);
        }

        Set<Role> resolvedRoles = resolveRoles(request.roles());

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setJobTitle(request.jobTitle() != null ? request.jobTitle().trim() : null);
        user.setActive(true);
        user.setRoles(resolvedRoles);

        user = userRepository.save(user);
        User actor = currentUserProvider.getCurrentUser();

        auditLogService.record(
                actor,
                actor.getUsername(),
                "USER_CREATED",
                "USER",
                String.valueOf(user.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of(
                        "createdUsername", user.getUsername(),
                        "roles", request.roles().stream().map(Enum::name).sorted().toList()
                )
        );
        return UserMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request, String clientIp) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        User actor = currentUserProvider.getCurrentUser();

        Set<String> previousRoles = user.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toCollection(TreeSet::new));

        if (request.email() != null && !request.email().isBlank()) {
            String email = request.email().trim().toLowerCase();
            if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmail(email)) {
                throw new ConflictException("Email already exists: " + email);
            }
            user.setEmail(email);
        }
        if (request.fullName() != null && !request.fullName().isBlank()) {
            user.setFullName(request.fullName().trim());
        }
        if (request.jobTitle() != null) {
            user.setJobTitle(request.jobTitle().trim());
        }
        if (request.active() != null) {
            if (!request.active() && user.getId().equals(actor.getId())) {
                throw new BadRequestException("Administrators cannot deactivate their own active account.");
            }
            user.setActive(request.active());
        }
        boolean rolesChanged = false;
        if (request.roles() != null && !request.roles().isEmpty()) {
            user.setRoles(resolveRoles(request.roles()));
            Set<String> newRoles = request.roles().stream()
                    .map(Enum::name)
                    .collect(Collectors.toCollection(TreeSet::new));
            rolesChanged = !previousRoles.equals(newRoles);
        }
        if (request.newPassword() != null && !request.newPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        }

        user = userRepository.save(user);

        auditLogService.record(
                actor,
                actor.getUsername(),
                rolesChanged ? "ROLE_CHANGED" : "USER_UPDATED",
                "USER",
                String.valueOf(user.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of(
                        "targetUsername", user.getUsername(),
                        "active", user.isActive(),
                        "roles", user.getRoles().stream().map(r -> r.getName().name()).sorted().toList()
                )
        );
        return UserMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void deactivateUser(Long id, String clientIp) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        User actor = currentUserProvider.getCurrentUser();

        if (user.getId().equals(actor.getId())) {
            throw new BadRequestException("Administrators cannot deactivate their own active account.");
        }

        user.setActive(false);
        userRepository.save(user);

        auditLogService.record(
                actor,
                actor.getUsername(),
                "USER_DEACTIVATED",
                "USER",
                String.valueOf(user.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("targetUsername", user.getUsername())
        );
    }

    private Set<Role> resolveRoles(Set<RoleName> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            throw new BadRequestException("At least one valid role must be specified.");
        }
        Set<Role> roles = new HashSet<>();
        for (RoleName name : roleNames) {
            Role role = roleRepository.findByName(name)
                    .orElseThrow(() -> new BadRequestException("Role not found: " + name));
            roles.add(role);
        }
        return roles;
    }
}
