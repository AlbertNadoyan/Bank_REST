package com.example.bankcards.service.impl;

import com.example.bankcards.constant.ErrorMessagesConstants;
import com.example.bankcards.dto.user.UserRequestDto;
import com.example.bankcards.dto.user.UserResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.UserAlreadyExistsException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.UserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private PasswordEncoder passwordEncoder;

    @Override
    public UserResponseDto getUserById(UUID userId) {
        logger.info("Fetching user with id: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("User not found: {}", userId);
                    return new UserNotFoundException(ErrorMessagesConstants.USER_NOT_FOUND_MESSAGE);
                });
        return userMapper.toDto(user);
    }

    @Override
    public List<UserResponseDto> getAllUsers() {
        logger.info("Fetching all users");
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Override
    public UserResponseDto createUser(UserRequestDto requestDto) {
        logger.info("Creating user with username: {}", requestDto.getUsername());

        if (userRepository.existsByUsername(requestDto.getUsername())) {
            logger.warn("Username already exists: {}", requestDto.getUsername());
            throw new UserAlreadyExistsException(ErrorMessagesConstants.USERNAME_ALREADY_EXISTS);
        }

        User user = userMapper.toEntity(requestDto);
        userRepository.save(user);
        logger.info("User successfully created: {}", user.getId());
        return userMapper.toDto(user);
    }

    @Override
    public UserResponseDto updateUser(UUID userId, UserRequestDto requestDto) {
        logger.info("Updating user with id: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("User not found: {}", userId);
                    return new UserNotFoundException(ErrorMessagesConstants.USER_NOT_FOUND_MESSAGE);
                });

        userMapper.updateUserFromDto(user, requestDto, passwordEncoder);
        userRepository.save(user);
        logger.info("User updated: {}", user.getId());
        return userMapper.toDto(user);
    }

    @Override
    public void deleteUserById(UUID userId) {
        logger.info("Deleting user with id: {}", userId);

        if (!userRepository.existsById(userId)) {
            logger.warn("User not found: {}", userId);
            throw new UserNotFoundException(ErrorMessagesConstants.USER_NOT_FOUND_MESSAGE);
        }

        userRepository.deleteById(userId);
        logger.info("User deleted: {}", userId);
    }
}
