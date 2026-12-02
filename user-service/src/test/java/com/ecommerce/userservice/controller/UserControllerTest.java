package com.ecommerce.userservice.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.ecommerce.userservice.dto.UserRequestDto;
import com.ecommerce.userservice.dto.UserResponseDto;
import com.ecommerce.userservice.service.UserService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.springframework.http.MediaType;

@WebMvcTest(UserController.class)
public class UserControllerTest {

     @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        UserResponseDto responseDto =
        new UserResponseDto(1L, "John", "john@gmail.com");

        when(userService.registerUser(any(UserRequestDto.class)))
        .thenReturn(responseDto);

        mockMvc.perform(
        post("/api/users")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "name": "John",
                    "email": "john@gmail.com"
                   
                }
            """)
    )
    .andExpect(status().isCreated())
    .andExpect(content().json("""
    {
        "id": 1,
        "name": "John",
        "email": "john@gmail.com"
    }
        """));
  
    }
  
}
