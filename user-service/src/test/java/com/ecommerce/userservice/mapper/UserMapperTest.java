package com.ecommerce.userservice.mapper;

import org.junit.jupiter.api.Test;

import com.ecommerce.userservice.dto.UserRequestDto;
import com.ecommerce.userservice.dto.UserResponseDto;
import com.ecommerce.userservice.model.User;

import static org.junit.jupiter.api.Assertions.*;

public class UserMapperTest {

    @Test
    void shouldConvertRequestDtoToEntity() {

    // Arrange
   
    String name = "manoj";
    String email = "manoj@gmail.com";

    UserRequestDto userRequestDto = new UserRequestDto();
    userRequestDto.setName(name);
    userRequestDto.setEmail(email);

    UserMapper userMapper = new UserMapper();

    // Act
      User user = userMapper.mapToEntity(userRequestDto);

    // Assert
        assertNull(user.getId());
        assertEquals("manoj", user.getName());
        assertEquals("manoj@gmail.com", user.getEmail());
   } 

   @Test
   void shouldConvertEntityToResponseDto(){

    // Arrange
    long id = 101L;
    String name = "DhanvikGowda";
    String email = "dhanvikgowda21@gmail.com";

    User user = new User();
    user.setId(id);
    user.setName(name);
    user.setEmail(email);

    //Act
    UserMapper userMapper = new UserMapper();
    UserResponseDto userResponseDto = userMapper.mapToResponseDto(user);

    //Assert
    assertEquals(id , userResponseDto.getId());
        assertEquals(name, userResponseDto.getName());
        assertEquals(email, userResponseDto.getEmail());
    
    }
    
}
