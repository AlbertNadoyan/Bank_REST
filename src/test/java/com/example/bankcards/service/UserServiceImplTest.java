package com.example.bankcards.service;

import com.example.bankcards.dto.user.UserRequestDto;
import com.example.bankcards.dto.user.UserResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Role;
import com.example.bankcards.exception.UserAlreadyExistsException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private UUID userId;
    private User user;
    private UserRequestDto requestDto;
    private UserResponseDto responseDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        userId = UUID.randomUUID();

        Set<Role> rolesAsSet = Set.of(Role.ROLE_USER);

        List<String> rolesAsList = rolesAsSet.stream()
                .map(Enum::name)
                .toList();

        requestDto = new UserRequestDto(
                "testuser",
                "password",
                true,
                rolesAsList
        );

        responseDto = new UserResponseDto(
                userId,
                "testuser",
                true,
                rolesAsList
        );

        user = User.builder()
                .id(userId)
                .username("testuser")
                .password("encodedPassword")
                .enabled(true)
                .roles(rolesAsSet)
                .build();
    }

    @Test
    void testGetUserById_Success() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(responseDto);

        UserResponseDto result = userService.getUserById(userId);

        assertEquals(responseDto, result);
        verify(userRepository).findById(userId);
        verify(userMapper).toDto(user);
    }

    @Test
    void testGetUserById_NotFound() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(userId));
    }

    @Test
    void testGetAllUsers() {
        List<User> users = List.of(user);
        List<UserResponseDto> dtos = List.of(responseDto);

        when(userRepository.findAll()).thenReturn(users);
        when(userMapper.toDto(user)).thenReturn(responseDto);

        List<UserResponseDto> result = userService.getAllUsers();

        assertEquals(dtos, result);
        verify(userRepository).findAll();
        verify(userMapper).toDto(user);
    }

    @Test
    void testCreateUser_Success() {
        when(userRepository.existsByUsername(requestDto.getUsername())).thenReturn(false);
        when(userMapper.toEntity(requestDto)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(responseDto);

        UserResponseDto result = userService.createUser(requestDto);

        assertEquals(responseDto, result);
        verify(userRepository).existsByUsername(requestDto.getUsername());
        verify(userRepository).save(user);
        verify(userMapper).toEntity(requestDto);
        verify(userMapper).toDto(user);
    }

    @Test
    void testCreateUser_AlreadyExists() {
        when(userRepository.existsByUsername(requestDto.getUsername())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> userService.createUser(requestDto));
    }

    @Test
    void testUpdateUser_Success() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        doNothing().when(userMapper).updateUserFromDto(user, requestDto, passwordEncoder);
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(responseDto);

        UserResponseDto result = userService.updateUser(userId, requestDto);

        assertEquals(responseDto, result);
        verify(userRepository).findById(userId);
        verify(userRepository).save(user);
        verify(userMapper).toDto(user);
    }

    @Test
    void testUpdateUser_NotFound() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.updateUser(userId, requestDto));
    }

    @Test
    void testDeleteUserById_Success() {
        when(userRepository.existsById(userId)).thenReturn(true);

        userService.deleteUserById(userId);

        verify(userRepository).existsById(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    void testDeleteUserById_NotFound() {
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> userService.deleteUserById(userId));
    }
}
