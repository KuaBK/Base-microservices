package com.cua.user.service;

import com.cua.user.dto.ApiResponse;
import com.cua.user.dto.UserRequest;
import com.cua.user.dto.UserResponse;
import com.cua.user.entity.User;
import com.cua.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    // Create
    public ApiResponse<UserResponse> createUser(UserRequest request) {
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .build();
        User saved = userRepository.save(user);
        return ApiResponse.success(HttpStatus.CREATED.value(), "User created successfully", toResponse(saved));
    }

    // Read all
    @Cacheable("allUsers")
    public ApiResponse<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
        return ApiResponse.success(HttpStatus.OK.value(), "Users fetched successfully", users);
    }

    // Read by ID
    public ApiResponse<UserResponse> getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return ApiResponse.success(HttpStatus.OK.value(), "User fetched successfully", toResponse(user));
    }

    // Update
    public ApiResponse<UserResponse> updateUser(UUID id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        User updated = userRepository.save(user);

        return ApiResponse.success(HttpStatus.OK.value(), "User updated successfully", toResponse(updated));
    }

    // Delete
    public ApiResponse<Void> deleteUser(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        userRepository.delete(user);
        return ApiResponse.success(HttpStatus.NO_CONTENT.value(), "User deleted successfully", null);
    }

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .build();
    }
}
