// actualizar y obtener reseñas
package com.skillswap.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public class ReviewDtos {

        public record CreateReviewRequest(
                        @NotNull(message = "La sesión es obligatoria") Long sessionId,

                        @NotNull(message = "La puntuación es obligatoria") @Min(value = 1, message = "La puntuación mínima es 1") @Max(value = 5, message = "La puntuación máxima es 5") Integer rating,

                        @Size(max = 1000, message = "El comentario no puede superar los 1000 caracteres") String comment) {
        }

        public record ReviewResponse(
                        Long id,
                        Long sessionId,
                        String skillTitle,
                        Long authorId,
                        String authorName,
                        String authorAvatarUrl,
                        Long targetUserId,
                        String targetUserName,
                        Integer rating,
                        String comment,
                        LocalDateTime createdAt) {
        }

        public record UserReviewsSummary(
                        Long userId,
                        double averageRating,
                        long totalReviews,
                        List<ReviewResponse> reviews) {
        }
}
