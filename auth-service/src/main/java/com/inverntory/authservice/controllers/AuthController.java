package com.inverntory.authservice.controllers;

import com.inverntory.authservice.dto.response.GenericResponse;
import com.inverntory.authservice.entities.Permission;
import com.inverntory.authservice.entities.Role;
import com.inverntory.authservice.enums.PermissionConstant;
import com.inverntory.authservice.enums.RoleConstant;
import com.inverntory.authservice.repositories.PermissionRepository;
import com.inverntory.authservice.repositories.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    PermissionRepository permissionRepository;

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
}
