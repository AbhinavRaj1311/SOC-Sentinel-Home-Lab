package com.socsentinel.service;

import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.user.CreateUserRequest;
import com.socsentinel.dto.user.UpdateUserRequest;
import com.socsentinel.dto.user.UserResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {

    PageResponse<UserResponse> listUsers(String search, Boolean active, Pageable pageable);

    List<UserResponse> listActiveAnalysts();

    UserResponse getUserById(Long id);

    UserResponse createUser(CreateUserRequest request, String clientIp);

    UserResponse updateUser(Long id, UpdateUserRequest request, String clientIp);

    void deactivateUser(Long id, String clientIp);
}
