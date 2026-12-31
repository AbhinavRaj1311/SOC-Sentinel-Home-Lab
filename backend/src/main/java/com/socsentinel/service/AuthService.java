package com.socsentinel.service;

import com.socsentinel.dto.auth.ChangePasswordRequest;
import com.socsentinel.dto.auth.LoginRequest;
import com.socsentinel.dto.auth.LoginResponse;
import com.socsentinel.dto.auth.UpdateProfileRequest;
import com.socsentinel.dto.user.UserResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request, String clientIp);

    void logout(String authorizationHeader, String clientIp);

    UserResponse getCurrentUser();

    UserResponse updateProfile(UpdateProfileRequest request, String clientIp);

    void changePassword(ChangePasswordRequest request, String clientIp);
}
