package com.ecommerce.userservice.mapper;

import org.springframework.stereotype.Component;

import com.ecommerce.userservice.dto.UserRequestDto;
import com.ecommerce.userservice.dto.UserResponseDto;
import com.ecommerce.userservice.model.User;

@Component
public class UserMapper {

    public User  mapToEntity(UserRequestDto userRequestDto){

        User user = new User();
        user.setName(userRequestDto.getName());
        user.setEmail(userRequestDto.getEmail());

        return user;

    }

    public UserResponseDto mapToResponseDto(User user){

       return new UserResponseDto(user.getId(), 
        user.getName(),
        user.getEmail());

    }
    
}
