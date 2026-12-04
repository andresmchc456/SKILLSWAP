// ReviewController.java: Controlador para las calificaciones
package com.skillswap.controller;

import com.skillswap.dto.ReviewDtos;
import com.skillswap.service.ReviewService;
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

@RestController // controller
@RequestMapping("/api/reviews") // endpoint para las calificaciones
@RequiredArgsConstructor // constructor con parámetros
@Tag(name = "Calificaciones", description = "Reseñas y puntuaciones de sesiones completadas") // anotación que describe
                                                                                              // la operación
public class ReviewController {// clase que maneja las peticiones relacionadas con las calificaciones

    private final ReviewService reviewService;// servicio de calificaciones

    @PostMapping // endpoint para crear una calificación
    @Operation(summary = "Calificar una sesión completada (1 a 5 estrellas)") // anotación que describe la operación
    public ResponseEntity<ReviewDtos.ReviewResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ReviewDtos.CreateReviewRequest request) {// crear una calificación
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.create(userDetails.getUsername(), request));
    }

    @GetMapping("/user/{userId}") // endpoint para obtener las calificaciones de un usuario
    @Operation(summary = "Obtener resumen y reseñas recibidas por un usuario") // anotación que describe la operación
    public ResponseEntity<ReviewDtos.UserReviewsSummary> getUserReviews(@PathVariable Long userId) {// obtener las
                                                                                                    // calificaciones de
                                                                                                    // un usuario
        return ResponseEntity.ok(reviewService.getUserReviews(userId));// retorna las calificaciones de un usuario
    }

    @GetMapping("/my-reviewed-sessions") // endpoint para obtener las calificaciones de un usuario
    @Operation(summary = "Listar IDs de sesiones que ya califiqué") // anotación que describe la operación
    public ResponseEntity<List<Long>> getMyReviewedSessions(@AuthenticationPrincipal UserDetails userDetails) {// obtener
                                                                                                               // las
                                                                                                               // calificaciones
                                                                                                               // de un
                                                                                                               // usuario
        return ResponseEntity.ok(reviewService.getMyReviewedSessionIds(userDetails.getUsername()));// retorna las
                                                                                                   // calificaciones de
                                                                                                   // un usuario
    }
}
