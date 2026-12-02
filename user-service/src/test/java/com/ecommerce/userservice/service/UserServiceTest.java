package com.ecommerce.userservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import com.ecommerce.userservice.dto.UserRequestDto;
import com.ecommerce.userservice.dto.UserResponseDto;
import com.ecommerce.userservice.exception.DuplicateEmailException;
import com.ecommerce.userservice.exception.UserNotFoundException;
import com.ecommerce.userservice.mapper.UserMapper;
import com.ecommerce.userservice.model.User;
import com.ecommerce.userservice.repository.UserRepository;
import org.hibernate.exception.ConstraintViolationException;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks 
    private UserService userService;

    @Test
    void shouldRegisterNewUserSuccessfully(){

        // ARRANGE

        UserRequestDto userRequestDto = new UserRequestDto("John", "john@gmail.com");

         User user = new User();
         user.setName("John");
         user.setEmail("john@gmail.com");

        User savedUser = new User(1L, "John", "john@gmail.com");

        UserResponseDto userResponseDto = new UserResponseDto(1L, "John", "john@gmail.com");

        // Tell Mockito how dependencies should behave

        when(userRepository.existsByEmail("john@gmail.com")).thenReturn(false);
        when(userMapper.mapToEntity(userRequestDto)).thenReturn(user);
        when(userRepository.saveAndFlush(user)).thenReturn(savedUser);
        when(userMapper.mapToResponseDto(savedUser)).thenReturn(userResponseDto);

        // ACT

        UserResponseDto actualResponse = userService.registerUser(userRequestDto);

        // ASSERT

        assertNotNull(actualResponse);

        assertEquals(1L, actualResponse.getId());
        assertEquals("John", actualResponse.getName());
        assertEquals("john@gmail.com", actualResponse.getEmail());

        verify(userRepository).existsByEmail("john@gmail.com");
        verify(userRepository).saveAndFlush(user);

        verify(userMapper).mapToEntity(userRequestDto);
        verify(userMapper).mapToResponseDto(savedUser);


    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        UserRequestDto userRequestDto = new UserRequestDto("John", "john@gmail.com");

        User user = new User();
         user.setName("John");
         user.setEmail("john@gmail.com");

       // User savedUser = new User(1L, "John", "john@gmail.com");

        when(userRepository.existsByEmail("john@gmail.com")).thenReturn(true);

                assertThrows(DuplicateEmailException.class, () -> {
                userService.registerUser(userRequestDto);
            });

        verify(userRepository, never()).saveAndFlush(any(User.class));

}

    @Test
    void shouldSaveUserExactlyOnce() {

        UserRequestDto requestDto = new UserRequestDto("John", "john@gmail.com");

        User user = new User();
        user.setName("John");
        user.setEmail("john@gmail.com");

        User savedUser = new User(1L, "John", "john@gmail.com");

        UserResponseDto responseDto = new UserResponseDto(1L, "John", "john@gmail.com");

        when(userRepository.existsByEmail("john@gmail.com")).thenReturn(false);

        when(userMapper.mapToEntity(requestDto)).thenReturn(user);

        when(userRepository.saveAndFlush(user)).thenReturn(savedUser);

        when(userMapper.mapToResponseDto(savedUser)).thenReturn(responseDto);

        userService.registerUser(requestDto);

        verify(userRepository, times(1)).saveAndFlush(any(User.class));

    }
     
    @Test 
    void shouldReturnUserWhenIdExists(){

         User savedUser = new User(1L, "John", "john@gmail.com");
         UserResponseDto responseDto = new UserResponseDto(1L, "John", "john@gmail.com");
         when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser));

         when(userMapper.mapToResponseDto(savedUser)).thenReturn(responseDto);

         UserResponseDto actualResponse = userService.findUserById(1L);

         assertNotNull(actualResponse);

        assertEquals(1L, actualResponse.getId());
        assertEquals("John", actualResponse.getName());
        assertEquals("john@gmail.com", actualResponse.getEmail());

        verify(userRepository).findById(1L);
        verify(userMapper).mapToResponseDto(savedUser);

    }

    
@Test
void shouldThrowUserNotFoundExceptionWhenIdDoesNotExist() {

    // ARRANGE

    when(userRepository.findById(100L)).thenReturn(Optional.empty());

    // ACT + ASSERT

    assertThrows(UserNotFoundException.class,() -> userService.findUserById(100L));

    // VERIFY

      verify(userRepository).findById(100L);

      verify(userMapper, never()).mapToResponseDto(any(User.class));
   }

   
@Test
void shouldReturnAllUsersSuccessfully() {

    // ARRANGE

    User user1 = new User(1L, "John", "john@gmail.com");
    User user2 = new User(2L, "gowda", "gowda@gmail.com");

    UserResponseDto responseDto1 =
            new UserResponseDto(1L, "John", "john@gmail.com");

    UserResponseDto responseDto2 =
            new UserResponseDto(2L, "gowda", "gowda@gmail.com");

    when(userRepository.findAll())
            .thenReturn(List.of(user1, user2));

    when(userMapper.mapToResponseDto(user1))
            .thenReturn(responseDto1);

    when(userMapper.mapToResponseDto(user2))
            .thenReturn(responseDto2);

    // ACT

    List<UserResponseDto> actualResponse =
            userService.findAllUsers();

    // ASSERT

    assertNotNull(actualResponse);
    assertEquals(2, actualResponse.size());

    assertEquals("John", actualResponse.get(0).getName());
    assertEquals("john@gmail.com", actualResponse.get(0).getEmail());

    assertEquals("gowda", actualResponse.get(1).getName());
    assertEquals("gowda@gmail.com", actualResponse.get(1).getEmail());

    // VERIFY

    verify(userRepository).findAll();
    verify(userMapper).mapToResponseDto(user1);
    verify(userMapper).mapToResponseDto(user2);
}


@Test
void shouldReturnEmptyListWhenNoUsersExist() {

    // ARRANGE

    when(userRepository.findAll()).thenReturn(List.of());

    // ACT

    List<UserResponseDto> actualResponse =
            userService.findAllUsers();

    // ASSERT

    assertNotNull(actualResponse);
    assertTrue(actualResponse.isEmpty());

    // VERIFY

    verify(userRepository).findAll();

    verify(userMapper, never())
            .mapToResponseDto(any(User.class));

        }

    @Test
    void shouldUpdateUserSuccessfully() {

        // Arrange
        Long userId = 1L;

        User existingUser = new User(
            1L, "John", "john@gmail.com"
        );

        UserRequestDto requestDto = new UserRequestDto(
            "John Updated", "johnupdated@gmail.com"
        );

        UserResponseDto expectedResponse = new UserResponseDto(
            1L, "John Updated", "johnupdated@gmail.com"
        );

        when(userRepository.findById(userId))
            .thenReturn(Optional.of(existingUser));

        when(userRepository.existsByEmailAndIdNot(
            "johnupdated@gmail.com", userId
        )).thenReturn(false);

        when(userMapper.mapToResponseDto(existingUser))
            .thenReturn(expectedResponse);


        // Act
        UserResponseDto actualResponse =
            userService.updateUser(userId, requestDto);


        // Assert
        assertNotNull(actualResponse);
        assertEquals(1L, actualResponse.getId());
        assertEquals("John Updated", actualResponse.getName());
        assertEquals("johnupdated@gmail.com", actualResponse.getEmail());

        assertEquals("John Updated", existingUser.getName());
        assertEquals("johnupdated@gmail.com", existingUser.getEmail());


        // Verify
        verify(userRepository).findById(userId);

        verify(userRepository).existsByEmailAndIdNot(
            "johnupdated@gmail.com", userId
        );

        verify(userRepository).flush();

        verify(userMapper).mapToResponseDto(existingUser);
    }


    @Test
    void shouldAllowUpdatingUserWithSameEmail() {

        // Arrange
        Long userId = 1L;

        User existingUser = new User(
            1L, "John", "john@gmail.com"
        );

        UserRequestDto requestDto = new UserRequestDto(
            "John Updated", "john@gmail.com"
        );

        UserResponseDto expectedResponse = new UserResponseDto(
            1L, "John Updated", "john@gmail.com"
        );

        when(userRepository.findById(userId))
            .thenReturn(Optional.of(existingUser));

        when(userRepository.existsByEmailAndIdNot(
            "john@gmail.com", userId
        )).thenReturn(false);

        when(userMapper.mapToResponseDto(existingUser))
            .thenReturn(expectedResponse);


        // Act
        UserResponseDto actualResponse =
            userService.updateUser(userId, requestDto);


        // Assert
        assertNotNull(actualResponse);
        assertEquals("John Updated", actualResponse.getName());
        assertEquals("john@gmail.com", actualResponse.getEmail());


        // Verify
        verify(userRepository).flush();
        verify(userMapper).mapToResponseDto(existingUser);
    }


    @Test
    void shouldThrowUserNotFoundExceptionWhenUpdatingNonExistingUser() {

        // Arrange
        Long userId = 100L;

        UserRequestDto requestDto = new UserRequestDto(
            "John", "john@gmail.com"
        );

        when(userRepository.findById(userId))
            .thenReturn(Optional.empty());


        // Act and Assert
        assertThrows(
            UserNotFoundException.class,
            () -> userService.updateUser(userId, requestDto)
        );


        // Verify
        verify(userRepository).findById(userId);

        verify(userRepository, never())
            .existsByEmailAndIdNot(anyString(), anyLong());

        verify(userRepository, never()).flush();

        verify(userMapper, never())
            .mapToResponseDto(any(User.class));
    }


    @Test
    void shouldThrowDuplicateEmailExceptionWhenEmailAlreadyBelongsToAnotherUser() {

        // Arrange
        Long userId = 1L;

        User existingUser = new User(
            1L, "John", "john@gmail.com"
        );

        UserRequestDto requestDto = new UserRequestDto(
            "John Updated", "another@gmail.com"
        );

        when(userRepository.findById(userId))
            .thenReturn(Optional.of(existingUser));

        when(userRepository.existsByEmailAndIdNot(
            "another@gmail.com", userId
        )).thenReturn(true);


        // Act and Assert
        assertThrows(
            DuplicateEmailException.class,
            () -> userService.updateUser(userId, requestDto)
        );


        // Verify
        verify(userRepository).findById(userId);

        verify(userRepository).existsByEmailAndIdNot(
            "another@gmail.com", userId
        );

        verify(userRepository, never()).flush();

        verify(userMapper, never())
            .mapToResponseDto(any(User.class));
    }


    @Test
    void shouldThrowDuplicateEmailExceptionWhenDatabaseEmailConstraintIsViolated() {

        // Arrange
        Long userId = 1L;

        User existingUser = new User(
            1L, "John", "john@gmail.com"
        );

        UserRequestDto requestDto = new UserRequestDto(
            "John Updated", "newemail@gmail.com"
        );

        when(userRepository.findById(userId))
            .thenReturn(Optional.of(existingUser));

        when(userRepository.existsByEmailAndIdNot(
            "newemail@gmail.com", userId
        )).thenReturn(false);

        ConstraintViolationException constraintException =
    mock(ConstraintViolationException.class);

    when(constraintException.getConstraintName())
    .thenReturn("uk_users_email");

        DataIntegrityViolationException databaseException =
            new DataIntegrityViolationException(
                "Database constraint violation",
                constraintException
            );

        doThrow(databaseException)
            .when(userRepository).flush();


        // Act and Assert
        assertThrows(
            DuplicateEmailException.class,
            () -> userService.updateUser(userId, requestDto)
        );


        // Verify
        verify(userRepository).flush();

        verify(userMapper, never())
            .mapToResponseDto(any(User.class));
    }


    @Test
    void shouldRethrowDataIntegrityViolationExceptionForOtherDatabaseConstraints() {

        // Arrange
        Long userId = 1L;

        User existingUser = new User(
            1L, "John", "john@gmail.com"
        );

        UserRequestDto requestDto = new UserRequestDto(
            "John Updated", "newemail@gmail.com"
        );

        when(userRepository.findById(userId))
            .thenReturn(Optional.of(existingUser));

        when(userRepository.existsByEmailAndIdNot(
            "newemail@gmail.com", userId
        )).thenReturn(false);

        ConstraintViolationException constraintException =
       mock(ConstraintViolationException.class);

       when(constraintException.getConstraintName())
    .thenReturn("uk_users_name");

        DataIntegrityViolationException databaseException =
            new DataIntegrityViolationException(
                "Database constraint violation",
                constraintException
            );

        doThrow(databaseException)
            .when(userRepository).flush();


        // Act and Assert
        DataIntegrityViolationException actualException =
            assertThrows(
                DataIntegrityViolationException.class,
                () -> userService.updateUser(userId, requestDto)
            );

        assertSame(databaseException, actualException);


        // Verify
        verify(userRepository).flush();

        verify(userMapper, never())
            .mapToResponseDto(any(User.class));
    }


    // =========================================
    // DELETE USER TEST CASES
    // =========================================

    @Test
    void shouldDeleteUserSuccessfully() {

        // Arrange
        Long userId = 1L;

        User existingUser = new User(
            1L, "John", "john@gmail.com"
        );

        when(userRepository.findById(userId))
            .thenReturn(Optional.of(existingUser));


        // Act
        userService.deleteUser(userId);


        // Assert
        // deleteUser() returns void, so there is no response to assert.


        // Verify
        verify(userRepository).findById(userId);
        verify(userRepository).delete(existingUser);
    }


    @Test
    void shouldThrowUserNotFoundExceptionWhenDeletingNonExistingUser() {

        // Arrange
        Long userId = 100L;

        when(userRepository.findById(userId))
            .thenReturn(Optional.empty());


        // Act and Assert
        assertThrows(
            UserNotFoundException.class,
            () -> userService.deleteUser(userId)
        );


        // Verify
        verify(userRepository).findById(userId);

        verify(userRepository, never())
            .delete(any(User.class));
    }



}

