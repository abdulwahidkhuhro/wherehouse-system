package com.inverntory.authservice.mapper;

import com.inverntory.authservice.dto.request.SignupRequest;
import com.inverntory.authservice.dto.response.SignupResponse;
import com.inverntory.authservice.entities.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SignupMapper {
    SignupResponse toSignupResponse(User user);
}
