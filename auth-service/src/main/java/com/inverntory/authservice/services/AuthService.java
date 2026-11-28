package com.inverntory.authservice.services;

import com.inverntory.authservice.dto.IpAddressAndUserAgent;
import com.inverntory.authservice.dto.IssuedToken;
import com.inverntory.authservice.dto.TokenPair;
import com.inverntory.authservice.dto.request.SignupRequest;
import com.inverntory.authservice.dto.request.LoginRequest;
import com.inverntory.authservice.dto.response.GenericResponse;

public interface AuthService {


    GenericResponse signup(SignupRequest request) throws Exception;

    IssuedToken login(LoginRequest request, IpAddressAndUserAgent ipAddressAndUserAgent);

    IssuedToken refresh(String refreshToken);

    void logout(String refreshToken);

    void logoutAll(Long userId);
}
