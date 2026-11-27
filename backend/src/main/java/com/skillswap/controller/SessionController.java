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

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
@Tag(name = "Agenda de Sesiones", description = "Programación de sesiones para intercambios aceptados")
public class SessionController {

    private final SessionService sessionService;

    @GetMapping
    @Operation(summary = "Listar mis sesiones agendadas")
    public ResponseEntity<List<SessionDtos.SessionResponse>> findMine(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(sessionService.findMySessions(userDetails.getUsername()));
    }

    @PostMapping
    @Operation(summary = "Agendar una nueva sesión")
    public ResponseEntity<SessionDtos.SessionResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SessionDtos.CreateSessionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sessionService.create(userDetails.getUsername(), request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Actualizar el estado de una sesión")
    public ResponseEntity<SessionDtos.SessionResponse> updateStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SessionDtos.UpdateSessionStatusRequest request
    ) {
        return ResponseEntity.ok(sessionService.updateStatus(id, userDetails.getUsername(), request));
    }
}
