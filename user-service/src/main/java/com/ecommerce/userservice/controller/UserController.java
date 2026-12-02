package com.ecommerce.userservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.userservice.dto.UserRequestDto;
import com.ecommerce.userservice.dto.UserResponseDto;
import com.ecommerce.userservice.service.UserService;
import java.util.List;

import jakarta.validation.Valid;

@RestController 
public class UserController {

    private final UserService userService;

        public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/api/users")
    public ResponseEntity<UserResponseDto> registerNewUser(@Valid @RequestBody UserRequestDto userRequestDto){

       UserResponseDto userResponseDto =  userService.registerUser(userRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(userResponseDto);

    }

    @GetMapping("/api/users/{id}")
    public ResponseEntity<UserResponseDto> findById(@PathVariable Long id){

        UserResponseDto userResponseDto = userService.findUserById(id);

        return ResponseEntity.ok(userResponseDto);

    }

    @GetMapping("/api/users")
    public ResponseEntity<List<UserResponseDto>> getAllUsers(){

           List<UserResponseDto> allUsers =  userService.findAllUsers();

           return ResponseEntity.ok(allUsers);

    }

    @PutMapping("/api/users/{id}")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequestDto userRequestDto){
        
       UserResponseDto userResponseDto =  userService.updateUser(id, userRequestDto);

       return ResponseEntity.ok(userResponseDto);
    }

    @DeleteMapping("/api/users/{id}")
    public ResponseEntity<Void> deleteUserById(@PathVariable Long id){

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
    
}
