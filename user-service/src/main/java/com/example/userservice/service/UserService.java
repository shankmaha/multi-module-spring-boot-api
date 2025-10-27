package com.example.userservice.service;

import com.example.common.exception.ResourceNotFoundException;
import com.example.userservice.dto.UserDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * User Service Implementation
 * In-memory storage for demonstration. Replace with actual database in production.
 */
@Service
@Slf4j
public class UserService {

    private final Map<Long, UserDto> userStorage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * Create a new user
     */
    public UserDto createUser(UserDto userDto) {
        log.info("Creating user: {}", userDto.getEmail());

        Long id = idGenerator.getAndIncrement();
        userDto.setId(id);
        userDto.setStatus("ACTIVE");
        userDto.setCreatedAt(LocalDateTime.now());
        userDto.setUpdatedAt(LocalDateTime.now());

        userStorage.put(id, userDto);

        log.info("User created successfully with ID: {}", id);
        return userDto;
    }

    /**
     * Get user by ID
     */
    public UserDto getUserById(Long id) {
        log.info("Fetching user with ID: {}", id);

        UserDto user = userStorage.get(id);
        if (user == null) {
            throw new ResourceNotFoundException("User", "id", id);
        }

        return user;
    }

    /**
     * Get all users
     */
    public List<UserDto> getAllUsers() {
        log.info("Fetching all users");
        return new ArrayList<>(userStorage.values());
    }

    /**
     * Update user
     */
    public UserDto updateUser(Long id, UserDto userDto) {
        log.info("Updating user with ID: {}", id);

        UserDto existingUser = getUserById(id);

        existingUser.setFirstName(userDto.getFirstName());
        existingUser.setLastName(userDto.getLastName());
        existingUser.setEmail(userDto.getEmail());
        existingUser.setPhone(userDto.getPhone());
        existingUser.setStatus(userDto.getStatus());
        existingUser.setUpdatedAt(LocalDateTime.now());

        userStorage.put(id, existingUser);

        log.info("User updated successfully");
        return existingUser;
    }

    /**
     * Delete user
     */
    public void deleteUser(Long id) {
        log.info("Deleting user with ID: {}", id);

        UserDto user = getUserById(id);
        userStorage.remove(id);

        log.info("User deleted successfully");
    }

    /**
     * Search users by email
     */
    public List<UserDto> searchUsersByEmail(String email) {
        log.info("Searching users by email: {}", email);

        return userStorage.values().stream()
                .filter(user -> user.getEmail().toLowerCase().contains(email.toLowerCase()))
                .collect(Collectors.toList());
    }
}