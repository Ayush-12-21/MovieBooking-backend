package com.movieticket.auth.service;

import com.movieticket.auth.dto.LoginRequest;
import com.movieticket.auth.dto.LoginResponse;
import com.movieticket.auth.dto.RegisterRequest;
import com.movieticket.auth.dto.UserProfileResponse;

public interface AuthService {
    UserProfileResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    UserProfileResponse getProfile(Long userId);
}
