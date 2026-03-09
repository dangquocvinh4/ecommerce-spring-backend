package com.dangquocvinh.api.mapper;

import com.dangquocvinh.api.dto.RegisterRequest;
import com.dangquocvinh.api.dto.UserDto;
import com.dangquocvinh.api.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);

    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "id", ignore = true)
    User toEntity(RegisterRequest registerRequest);
}
