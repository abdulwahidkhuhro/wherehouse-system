package com.inverntory.authservice.services.impl;

import com.inverntory.authservice.dto.TokenPair;
import com.inverntory.authservice.dto.request.LoginRequest;
import com.inverntory.authservice.dto.request.SignupRequest;
import com.inverntory.authservice.dto.response.GenericResponse;
import com.inverntory.authservice.entities.Role;
import com.inverntory.authservice.entities.User;
import com.inverntory.authservice.enums.RoleConstant;
import com.inverntory.authservice.repositories.UserRepository;
import com.inverntory.authservice.security.JwtAuthenticationFilter;
import com.inverntory.authservice.services.AuthService;
import jakarta.ws.rs.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthServiceImpl implements AuthService {

    private AuthenticationManager authenticationManager;

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Override
    public GenericResponse signup(SignupRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            logger.error("Username already exists: {}", request.getEmail());
            throw new BadRequestException("Username is already registered!");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        assignPermissions(request.getRoles(), user);


        return new GenericResponse(true, userRepository.save(user));
    }

    @Override
    public TokenPair login(LoginRequest request) {
        return null;
    }

    @Override
    public TokenPair refresh(String refreshToken) {
        return null;
    }

    @Override
    public void logout(String refreshToken) {

    }

    @Override
    public void logoutAll(Long userId) {

    }

    private void assignPermissions(List<RoleConstant> roles, User user){
        for(RoleConstant roleConstant : roles){
            Role role = new Role(roleConstant.name());
            user.addRole(role);
        }
    }
}
