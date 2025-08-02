package com.example.bankcards.service;

import com.example.bankcards.dto.user.UserRequestDto;
import com.example.bankcards.dto.user.UserResponseDto;

import java.util.List;
import java.util.UUID;

public interface UserService {

    UserResponseDto getUserById(UUID userId);

    List<UserResponseDto> getAllUsers();

    UserResponseDto createUser(UserRequestDto requestDto);

    UserResponseDto updateUser(UUID userId, UserRequestDto requestDto);

    void deleteUserById(UUID userId);
}
