package com.booking_api.service;

import com.booking_api.dto.AuthResponse;
import com.booking_api.dto.LoginRequest;
import com.booking_api.dto.SignupRequest;

public interface AuthService {
    AuthResponse signup(SignupRequest request);
    AuthResponse login(LoginRequest request);
}
