package com.inverntory.authservice.controllers;

import com.inverntory.authservice.dto.IpAddressAndUserAgent;
import com.inverntory.authservice.dto.IssuedToken;
import com.inverntory.authservice.dto.request.LoginRequest;
import com.inverntory.authservice.dto.request.SignupRequest;
import com.inverntory.authservice.dto.response.GenericResponse;
import com.inverntory.authservice.entities.Permission;
import com.inverntory.authservice.entities.Role;
import com.inverntory.authservice.entities.User;
import com.inverntory.authservice.enums.PermissionConstant;
import com.inverntory.authservice.enums.RoleConstant;
import com.inverntory.authservice.repositories.PermissionRepository;
import com.inverntory.authservice.repositories.RoleRepository;
import com.inverntory.authservice.repositories.UserRepository;
import com.inverntory.authservice.services.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth/**")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);


    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(RoleRepository roleRepository, PermissionRepository permissionRepository, AuthService authService, UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @GetMapping("/db")
    public GenericResponse loadRolesAndPermissionsInDb(){

        for(RoleConstant roleConstant : RoleConstant.values()){
            Role role = new Role(roleConstant.name());
            for(PermissionConstant permissionConstant : roleConstant.getPermissions()){
                Permission permission = new Permission(permissionConstant.name());

                permissionRepository.save(permission);
            }
            roleRepository.save(role);
        }
        return new GenericResponse(true, "Data stored successfully");
    }

    @PostMapping("/signup")
    public GenericResponse signUp(@RequestBody SignupRequest request) throws Exception{
        logger.info("signUp() -> request started.");
        GenericResponse response = authService.signup(request);
        logger.info("signUp() -> request completed.");
        return response;
    }

    @PostMapping("/login")
    public GenericResponse login(@RequestBody LoginRequest request,
                                 @RequestHeader(name = "ip-address") String ipAddress,
                                 @RequestHeader("user-agent") String userAgent)throws Exception{
        logger.info("login() -> request started.");
        IssuedToken issuedToken = authService.login(request, new IpAddressAndUserAgent(ipAddress, userAgent));
        logger.info("login() -> request completed.");
        return new GenericResponse(true, issuedToken);
    }
}
