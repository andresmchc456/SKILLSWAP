//importaciones y librerias necesarias
package com.skillswap.controller;

import com.skillswap.dto.SessionDtos;
import com.skillswap.service.SessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // define que es un controlador
@RequestMapping("/api/sessions") // ruta principal de la API
@RequiredArgsConstructor // crea el constructor con los parámetros necesarios
@Tag(name = "Agenda de Sesiones", description = "Programación de sesiones para intercambios aceptados") // anotación que
                                                                                                        // describe la
                                                                                                        // operación
public class SessionController {// clase que maneja las peticiones relacionadas con las sesiones

    private final SessionService sessionService;// servicio de sesiones

    @GetMapping // endpoint para obtener las sesiones agendadas
    @Operation(summary = "Listar mis sesiones agendadas") // anotación que describe la operación
    public ResponseEntity<List<SessionDtos.SessionResponse>> findMine(// obtener las sesiones agendadas
            @AuthenticationPrincipal UserDetails userDetails) {// obtener las sesiones agendadas
        return ResponseEntity.ok(sessionService.findMySessions(userDetails.getUsername()));// retorna las sesiones
                                                                                           // agendadas
    }

    @PostMapping // endpoint para crear una sesión
    @Operation(summary = "Agendar una nueva sesión") // anotación que describe la operación
    public ResponseEntity<SessionDtos.SessionResponse> create(//
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SessionDtos.CreateSessionRequest request) {// crear una sesión
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sessionService.create(userDetails.getUsername(), request));
    }

    @PatchMapping("/{id}/status") // endpoin para actualizar el estado de una sesión
    @Operation(summary = "Actualizar el estado de una sesión") // anotación que describe la operación
    public ResponseEntity<SessionDtos.SessionResponse> updateStatus(
            @PathVariable Long id, // identificador de la sesión
            @AuthenticationPrincipal UserDetails userDetails, // usuario que realiza la operación
            @Valid @RequestBody SessionDtos.UpdateSessionStatusRequest request) {// actualizar el estado de una sesión
        return ResponseEntity.ok(sessionService.updateStatus(id, userDetails.getUsername(), request));
    }
}
