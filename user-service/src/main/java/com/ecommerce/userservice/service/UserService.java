package com.ecommerce.userservice.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.ecommerce.userservice.dto.UserRequestDto;
import com.ecommerce.userservice.dto.UserResponseDto;
import com.ecommerce.userservice.exception.DuplicateEmailException;
import com.ecommerce.userservice.exception.UserNotFoundException;
import com.ecommerce.userservice.mapper.UserMapper;
import com.ecommerce.userservice.model.User;
import com.ecommerce.userservice.repository.UserRepository;

import org.springframework.transaction.annotation.Transactional;
import org.hibernate.exception.ConstraintViolationException;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Transactional
    public UserResponseDto registerUser(UserRequestDto userRequestDto){

        if(userRepository.existsByEmail(userRequestDto.getEmail())){
            throw new DuplicateEmailException("Email already exists");
        }

        User user = userMapper.mapToEntity(userRequestDto);
        User savedUser;

        try{

            savedUser =  userRepository.saveAndFlush(user);

        }catch(DataIntegrityViolationException ex){

            if(isEmailUniqueConstraintViolation(ex)){
                throw new DuplicateEmailException("Email already exists");
            }

            throw ex;
            
        }
            // UserResponseDto userResponseDto = userMapper.mapToResponseDto(savedUser);
            //  return userResponseDto;

            return userMapper.mapToResponseDto(savedUser);
         
    }

       
    @Transactional(readOnly = true)
    public UserResponseDto findUserById(Long id){

        User user = userRepository.findById(id)
        .orElseThrow(() ->  new UserNotFoundException("User not found with id: " + id));

    //    UserResponseDto userResponseDto =  userMapper.mapToResponseDto(user);
    //    return userResponseDto;

        return  userMapper.mapToResponseDto(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> findAllUsers(){

        List<User> allUsers = userRepository.findAll();

        // List<UserResponseDto> allUserResponse = allUsers.stream()
        // .map(user -> userMapper.mapToResponseDto(user)).toList();

        List<UserResponseDto> allUserResponse = allUsers.stream()
         .map(userMapper::mapToResponseDto).toList();

        return allUserResponse;
    }

    @Transactional
    public UserResponseDto updateUser(Long id, UserRequestDto userRequestDto){

           User user = userRepository.findById(id).orElseThrow(()-> new UserNotFoundException("User not found with id: " + id));

            if(userRepository.existsByEmailAndIdNot(userRequestDto.getEmail(), id)){

                throw new DuplicateEmailException("Email already exists");
            }
            user.setName(userRequestDto.getName());
            user.setEmail(userRequestDto.getEmail());

            try {
                    userRepository.flush();

                } catch(DataIntegrityViolationException ex){

                  if(isEmailUniqueConstraintViolation(ex)){
                  throw new DuplicateEmailException("Email already exists");
                     }
  
                      throw ex;
            
                }

            //UserResponseDto userResponseDto =  userMapper.mapToResponseDto(user);
            //return userResponseDto;

           return userMapper.mapToResponseDto(user);

    }

    @Transactional
    public void deleteUser(Long id){

        User user = userRepository.findById(id).orElseThrow(()-> new UserNotFoundException("User not found with id: " + id));

        userRepository.delete(user);
    }

    private boolean isEmailUniqueConstraintViolation(DataIntegrityViolationException ex) {

    Throwable cause = ex;

    while (cause != null) {

        if (cause instanceof ConstraintViolationException violationException) {

            String constraintName = violationException.getConstraintName();

            return "uk_users_email".equals(constraintName);
        }

        cause = cause.getCause();
    }

    return false;
 }

}


