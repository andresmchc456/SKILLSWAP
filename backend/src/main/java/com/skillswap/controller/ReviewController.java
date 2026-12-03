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

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Calificaciones", description = "Reseñas y puntuaciones de sesiones completadas")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @Operation(summary = "Calificar una sesión completada (1 a 5 estrellas)")
    public ResponseEntity<ReviewDtos.ReviewResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ReviewDtos.CreateReviewRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.create(userDetails.getUsername(), request));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Obtener resumen y reseñas recibidas por un usuario")
    public ResponseEntity<ReviewDtos.UserReviewsSummary> getUserReviews(@PathVariable Long userId) {
        return ResponseEntity.ok(reviewService.getUserReviews(userId));
    }

    @GetMapping("/my-reviewed-sessions")
    @Operation(summary = "Listar IDs de sesiones que ya califiqué")
    public ResponseEntity<List<Long>> getMyReviewedSessions(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(reviewService.getMyReviewedSessionIds(userDetails.getUsername()));
    }
}
