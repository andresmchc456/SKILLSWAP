// envia los datos de login y registro
package com.skillswap.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {

        public record LoginRequest(
                        @NotBlank(message = "El email es obligatorio") @Email(message = "El formato del email no es válido") String email,

                        @NotBlank(message = "La contraseña es obligatoria") String password) {
        }

        public record RegisterRequest(
                        @NotBlank(message = "El nombre es obligatorio") @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres") String name,

                        @NotBlank(message = "El email es obligatorio") @Email(message = "El formato del email no es válido") String email,

                        @NotBlank(message = "La contraseña es obligatoria") @Size(min = 6, max = 100, message = "La contraseña debe tener al menos 6 caracteres") String password,

                        String bio,
                        String location) {
        }

        public record AuthResponse(
                        String token,
                        UserDtos.UserResponse user) {
        }
}
