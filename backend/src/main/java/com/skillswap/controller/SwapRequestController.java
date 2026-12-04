//para crear y gestionar los trueques de habilidades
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

@RestController // indica que la clase es un controlador REST
@RequestMapping("/api/swaps") // indica que la clase es un controlador REST
@RequiredArgsConstructor // indica que la clase es un controlador REST
@Tag(name = "Solicitudes de Intercambio", description = "Creación y gestión de trueques de habilidades")
public class SwapRequestController {

    private final SwapRequestService swapRequestService; // indica que la clase es un controlador REST

    @GetMapping //
    @Operation(summary = "Listar mis solicitudes enviadas y recibidas") // me devuelve la info de las solicitudes
                                                                        // enviadas y recibidas por el usuario
                                                                        // autenticado
    public ResponseEntity<List<SwapRequestDtos.SwapRequestResponse>> findMine( // recibe los datos del usuario
                                                                               // autenticado
            @AuthenticationPrincipal UserDetails userDetails // UserDetails es una interface de Spring Security que
                                                             // representa al usuario autenticado
    ) {
        return ResponseEntity.ok(swapRequestService.findMyRequests(userDetails.getUsername()));// llama al servicio
                                                                                               // swapRequestService y
                                                                                               // me devuelve la info de
                                                                                               // las solicitudes
                                                                                               // enviadas y recibidas
                                                                                               // por el usuario
                                                                                               // autenticado
    }

    @PostMapping // envia una solicitud de intercambio
    @Operation(summary = "Enviar una solicitud de intercambio") // me devuelve la info de las solicitudes enviadas y
                                                                // recibidas por el usuario autenticado
    public ResponseEntity<SwapRequestDtos.SwapRequestResponse> create( // recibe los datos del usuario autenticado
            @AuthenticationPrincipal UserDetails userDetails, // UserDetails es una interface de Spring Security que
                                                              // representa al usuario autenticado
            @Valid @RequestBody SwapRequestDtos.CreateSwapRequest request // request es un objeto que contiene la
                                                                          // información de la solicitud de intercambio
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(swapRequestService.create(userDetails.getUsername(), request));
    }

    @PatchMapping("/{id}/status") // Actualiza el estado de una solicitud
    @Operation(summary = "Actualizar estado de una solicitud (ACCEPTED, REJECTED, CANCELLED, COMPLETED)") // me devuelve
                                                                                                          // la info de
                                                                                                          // las
                                                                                                          // solicitudes
                                                                                                          // enviadas y
                                                                                                          // recibidas
                                                                                                          // por el
                                                                                                          // usuario
                                                                                                          // autenticado
    public ResponseEntity<SwapRequestDtos.SwapRequestResponse> updateStatus( // recibe los datos del usuario autenticado
            @PathVariable Long id, // UserDetails es una interface de Spring Security que representa al usuario
                                   // autenticado
            @AuthenticationPrincipal UserDetails userDetails, // UserDetails es una interface de Spring Security que
                                                              // representa al usuario autenticado
            @Valid @RequestBody SwapRequestDtos.UpdateSwapStatusRequest request // request es un objeto que contiene la
                                                                                // información de la solicitud de
                                                                                // intercambio
    ) {
        return ResponseEntity.ok(swapRequestService.updateStatus(id, userDetails.getUsername(), request));// llama al
                                                                                                          // servicio
                                                                                                          // swapRequestService
                                                                                                          // y me
                                                                                                          // devuelve la
                                                                                                          // info de las
                                                                                                          // solicitudes
                                                                                                          // enviadas y
                                                                                                          // recibidas
                                                                                                          // por el
                                                                                                          // usuario
                                                                                                          // autenticado
    }
}
