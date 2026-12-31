package com.socsentinel.controller;

import com.socsentinel.dto.ApiResponse;
import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.user.CreateUserRequest;
import com.socsentinel.dto.user.UpdateUserRequest;
import com.socsentinel.dto.user.UserResponse;
import com.socsentinel.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "Role-based user management (SUPER_ADMIN) and analyst lookup")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "List users with optional search and active filter (SUPER_ADMIN only)")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> listUsers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Sort sort = "asc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), sort);
        return ResponseEntity.ok(ApiResponse.ok(userService.listUsers(search, active, pageable)));
    }

    @GetMapping("/analysts")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOC_ANALYST_L1', 'SOC_ANALYST_L2', 'SOC_ANALYST_L3')")
    @Operation(summary = "List active analysts for alert and incident assignment")
    public ResponseEntity<ApiResponse<List<UserResponse>>> listAnalysts() {
        return ResponseEntity.ok(ApiResponse.ok(userService.listActiveAnalysts()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Get user by ID (SUPER_ADMIN only)")
    public ResponseEntity<ApiResponse<UserResponse>> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getUserById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Create a new user account (SUPER_ADMIN only)")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request,
            HttpServletRequest httpRequest) {
        UserResponse created = userService.createUser(request, resolveClientIp(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("User created successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Update user details, roles, or activation status (SUPER_ADMIN only)")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(
                ApiResponse.ok("User updated successfully",
                        userService.updateUser(id, request, resolveClientIp(httpRequest)))
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Deactivate a user account (SUPER_ADMIN only)")
    public ResponseEntity<ApiResponse<Void>> deactivateUser(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        userService.deactivateUser(id, resolveClientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.ok("User deactivated successfully", null));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
