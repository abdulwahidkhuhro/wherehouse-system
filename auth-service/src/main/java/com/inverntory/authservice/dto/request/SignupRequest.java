package com.inverntory.authservice.dto.request;

import com.inverntory.authservice.enums.RoleConstant;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public class SignupRequest {

    private String email;
    private String username;
    private String password;
    private List<RoleConstant> roles;

    public SignupRequest() {
    }

    public SignupRequest(String email, String username, String password) {
        this.email = email;
        this.username = username;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public List<RoleConstant> getRoles() {
        return roles;
    }

    public void setRoles(List<RoleConstant> roles) {
        this.roles = roles;
    }
}