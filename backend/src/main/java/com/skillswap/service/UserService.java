package com.skillswap.service;

import com.skillswap.dto.UserDtos;
import com.skillswap.entity.User;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    public UserDtos.UserResponse getProfile(String email) {
        return toResponse(findByEmail(email));
    }

    public UserDtos.UserResponse getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return toResponse(user);
    }

    @Transactional
    public UserDtos.UserResponse updateProfile(String email, UserDtos.UpdateProfileRequest request) {
        User user = findByEmail(email);
        user.setName(request.name());
        user.setBio(request.bio());
        user.setLocation(request.location());
        user.setInterests(request.interests());
        user.setAvailability(request.availability());
        if (request.preferredModality() != null && !request.preferredModality().isBlank()) {
            user.setPreferredModality(request.preferredModality());
        }
        if (request.avatarUrl() != null && !request.avatarUrl().isBlank()) {
            user.setAvatarUrl(request.avatarUrl());
        }
        return toResponse(userRepository.save(user));
    }

    public List<UserDtos.UserResponse> findAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UserDtos.UserResponse toResponse(User user) {
        return new UserDtos.UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getBio(),
                user.getLocation(),
                user.getInterests(),
                user.getAvailability(),
                user.getPreferredModality(),
                user.getRole(),
                user.getAvatarUrl(),
                user.getCreatedAt()
        );
    }
}
