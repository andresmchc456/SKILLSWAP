package com.skillswap.controller;

import com.skillswap.dto.SwapRequestDtos;
import com.skillswap.service.SwapRequestService;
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
@RequestMapping("/api/swaps")
@RequiredArgsConstructor
@Tag(name = "Solicitudes de Intercambio", description = "Creación y gestión de trueques de habilidades")
public class SwapRequestController {

    private final SwapRequestService swapRequestService;

    @GetMapping
    @Operation(summary = "Listar mis solicitudes enviadas y recibidas")
    public ResponseEntity<List<SwapRequestDtos.SwapRequestResponse>> findMine(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(swapRequestService.findMyRequests(userDetails.getUsername()));
    }

    @PostMapping
    @Operation(summary = "Enviar una solicitud de intercambio")
    public ResponseEntity<SwapRequestDtos.SwapRequestResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SwapRequestDtos.CreateSwapRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(swapRequestService.create(userDetails.getUsername(), request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Actualizar estado de una solicitud (ACCEPTED, REJECTED, CANCELLED, COMPLETED)")
    public ResponseEntity<SwapRequestDtos.SwapRequestResponse> updateStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SwapRequestDtos.UpdateSwapStatusRequest request
    ) {
        return ResponseEntity.ok(swapRequestService.updateStatus(id, userDetails.getUsername(), request));
    }
}
