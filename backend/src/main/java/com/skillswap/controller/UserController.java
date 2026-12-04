//para gestiona el perfil de usuario, obtener el perfil, actualizar el perfil, consultar el perfil de otro usuario y listar todos los usuarios
package com.skillswap.controller;

import com.skillswap.dto.UserDtos;
import com.skillswap.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST encargado de gestionar las operaciones relacionadas con los
 * perfiles de usuario.
 * Expone endpoints bajo la ruta base "/api/users".
 */
@RestController // Indica que esta clase maneja peticiones HTTP y serializa las respuestas a
                // JSON
@RequestMapping("/api/users") // Ruta base para todos los endpoints de este controlador
@RequiredArgsConstructor // Genera un constructor con los campos 'final' para la inyección de
                         // dependencias
@Tag(name = "Usuarios", description = "Gestión del perfil de usuario") // Agrupa los endpoints en la documentación
                                                                       // Swagger/OpenAPI
public class UserController {

    // Servicio que contiene la lógica de negocio para la gestión de usuarios
    private final UserService userService;

    /**
     * Obtiene la información del perfil del usuario que tiene la sesión iniciada
     * actualmente.
     *
     * @param userDetails Objeto inyectado por Spring Security con los datos del
     *                    usuario autenticado.
     * @return ResponseEntity con los datos del perfil del usuario (HTTP 200 OK).
     */
    @GetMapping("/me")
    @Operation(summary = "Obtener perfil del usuario autenticado")
    public ResponseEntity<UserDtos.UserResponse> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        // Extrae el nombre de usuario (o correo) desde el contexto de seguridad y
        // consulta su perfil
        return ResponseEntity.ok(userService.getProfile(userDetails.getUsername()));
    }

    /**
     * Actualiza los datos del perfil del usuario autenticado.
     *
     * @param userDetails Datos del usuario autenticado en el contexto de seguridad.
     * @param request     DTO con los nuevos datos del perfil; se valida
     *                    automáticamente mediante @Valid.
     * @return ResponseEntity con el perfil actualizado (HTTP 200 OK).
     */
    @PutMapping("/me")
    @Operation(summary = "Actualizar perfil del usuario autenticado")
    public ResponseEntity<UserDtos.UserResponse> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UserDtos.UpdateProfileRequest request) {
        // Delega la actualización al servicio identificando al usuario por su username
        // autenticado
        return ResponseEntity.ok(userService.updateProfile(userDetails.getUsername(), request));
    }

    /**
     * Consulta la información pública del perfil de cualquier usuario a partir de
     * su ID.
     *
     * @param id Identificador único del usuario a consultar (extraído de la URL).
     * @return ResponseEntity con los datos públicos del usuario encontrado (HTTP
     *         200 OK).
     */
    @GetMapping("/{id}")
    @Operation(summary = "Consultar perfil público de otro usuario")
    public ResponseEntity<UserDtos.UserResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    /**
     * Obtiene el listado completo de todos los usuarios registrados en la
     * plataforma.
     * Acceso restringido exclusivamente a usuarios con rol de administrador.
     *
     * @return ResponseEntity con la lista de todos los perfiles de usuario (HTTP
     *         200 OK).
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')") // Verifica antes de ejecutar el método que el usuario tenga el rol ADMIN
    @Operation(summary = "Listar todos los usuarios (Solo ADMIN)")
    public ResponseEntity<List<UserDtos.UserResponse>> findAll() {
        return ResponseEntity.ok(userService.findAll());
    }
}