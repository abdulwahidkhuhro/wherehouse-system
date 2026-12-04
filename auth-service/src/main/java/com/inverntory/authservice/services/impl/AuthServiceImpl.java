package com.inverntory.authservice.services.impl;

import com.inverntory.authservice.dto.IpAddressAndUserAgent;
import com.inverntory.authservice.dto.IssuedToken;
import com.inverntory.authservice.dto.TokenPair;
import com.inverntory.authservice.dto.request.LoginRequest;
import com.inverntory.authservice.dto.request.SignupRequest;
import com.inverntory.authservice.dto.response.GenericResponse;
import com.inverntory.authservice.entities.Role;
import com.inverntory.authservice.entities.User;
import com.inverntory.authservice.enums.RoleConstant;
import com.inverntory.authservice.mapper.SignupMapper;
import com.inverntory.authservice.repositories.RoleRepository;
import com.inverntory.authservice.repositories.UserRepository;
import com.inverntory.authservice.security.JwtAuthenticationFilter;
import com.inverntory.authservice.services.AuthService;
import com.inverntory.authservice.utils.TokenService;
import jakarta.ws.rs.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public GenericResponse signup(SignupRequest request) throws Exception{

        if (userRepository.existsByEmail(request.getUsername())){
            logger.error("Username already exists: {}", request.getEmail());
            throw new BadRequestException("Username is already registered!");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        assignPermissions(request.getRoles(), user);
        userRepository.save(user);

        return new GenericResponse(true, user.getId());
    }

    @Override
    public IssuedToken login(LoginRequest request, IpAddressAndUserAgent ipAddressAndUserAgent) {
        logger.info("signUp() -> request started.");

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User with requested user name not found"));

        try {
            Authentication authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

            user.setFailedLoginCount(0);
            user.setLastLoginAt(Instant.now());
            userRepository.save(user);

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            IssuedToken issuedToken = tokenService.issueTokens(userDetails, ipAddressAndUserAgent);
            return issuedToken;
        }catch (BadCredentialsException exception){
            logger.info("Bad credentials exception...");
            throw exception;
        }catch (Exception exception){
            logger.error("Authentication failed...");
            exception.printStackTrace();
        }
        logger.info("signUp() -> request completed.");
        return null;
    }

    @Override
    public IssuedToken refresh(String refreshToken) {
        return null;
    }

    @Override
    public void logout(String refreshToken) {

    }

    @Override
    public void logoutAll(Long userId) {

    }

    private void assignPermissions(List<RoleConstant> roles, User user)throws Exception{
        for(RoleConstant roleConstant : roles){
            Role role = roleRepository.findByName(roleConstant.name()).orElseThrow(() -> new Exception("Role not found."));
            user.addRole(role);
        }
    }
}
