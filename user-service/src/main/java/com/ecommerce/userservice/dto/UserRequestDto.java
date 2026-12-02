package com.ecommerce.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserRequestDto {

    @NotBlank (message = " name should not be empty ")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    private String name;
    
    @NotBlank 
    @Email (message = "please provide valid email")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    private String email;

    public UserRequestDto(){

    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserRequestDto(String name, String email) {
        this.name = name;
        this.email = email;
    }

     
}
