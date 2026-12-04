// DTOs para el manejo de usuarios
//DTOs es para el intercambio de datos entre el cliente y el servidor
package com.skillswap.dto;

import com.skillswap.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class UserDtos {

        public record UserResponse(
                        Long id,
                        String name,
                        String email,
                        String bio,
                        String location,
                        String interests,
                        String availability,
                        String preferredModality,
                        Role role,
                        String avatarUrl,
                        LocalDateTime createdAt) {
        }

        public record UpdateProfileRequest(
                        @NotBlank(message = "El nombre es obligatorio") @Size(min = 2, max = 100) String name,
                        String bio,
                        String location,
                        String interests,
                        String availability,
                        String preferredModality,
                        String avatarUrl) {
        }
}
