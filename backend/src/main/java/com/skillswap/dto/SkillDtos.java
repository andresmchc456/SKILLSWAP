// crear,actualizar y obtener habilidades
package com.skillswap.dto;

import com.skillswap.entity.SkillLevel;
import com.skillswap.entity.SkillType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class SkillDtos {

        public record SkillRequest(
                        @NotNull(message = "La categoría es obligatoria") Long categoryId,

                        @NotBlank(message = "El título es obligatorio") @Size(min = 3, max = 120) String title,

                        @NotBlank(message = "La descripción es obligatoria") String description,

                        @NotNull(message = "El tipo (OFFER/SEEK) es obligatorio") SkillType type,

                        @NotNull(message = "El nivel es obligatorio") SkillLevel level,

                        String availability) {
        }

        public record ReportSkillRequest(
                        @NotBlank(message = "El motivo del reporte es obligatorio") @Size(min = 5, max = 500, message = "El motivo debe tener entre 5 y 500 caracteres") String reason) {
        }

        public record SkillResponse(
                        Long id,
                        String title,
                        String description,
                        SkillType type,
                        SkillLevel level,
                        String availability,
                        boolean reported,
                        String reportReason,
                        Long categoryId,
                        String categoryName,
                        Long userId,
                        String userName,
                        String userLocation,
                        String userAvatarUrl,
                        LocalDateTime createdAt) {
        }
}
