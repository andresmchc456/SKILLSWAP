// AuthController: clase que maneja las peticiones relacionadas con la autenticación
package com.skillswap.controller;

import com.skillswap.dto.AuthDtos;
import com.skillswap.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth") // endpoint para la autenticación
@RequiredArgsConstructor // constructor con parámetros
@Tag(name = "Autenticación", description = "Registro e inicio de sesión con JWT")
public class AuthController {// clase que maneja las peticiones relacionadas con la autenticación

    private final AuthService authService; // servicio de autenticación

    @PostMapping("/register") // endpoint para el registro
    @Operation(summary = "Registrar un nuevo usuario") // anotación que describe la operación
    public ResponseEntity<AuthDtos.AuthResponse> register(@Valid @RequestBody AuthDtos.RegisterRequest request) {// registro
                                                                                                                 // de
                                                                                                                 // un
                                                                                                                 // nuevo
                                                                                                                 // usuario
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));// retorna la respuesta del
                                                                                             // servicio de
                                                                                             // autenticación
    }

    @PostMapping("/login") // endpoint para el inicio de sesión
    @Operation(summary = "Iniciar sesión y obtener token JWT") // anotación que describe la operación
    public ResponseEntity<AuthDtos.AuthResponse> login(@Valid @RequestBody AuthDtos.LoginRequest request) {// inicio de
                                                                                                           // sesión
        return ResponseEntity.ok(authService.login(request));// retorna la respuesta del servicio de autenticación
    }
}
