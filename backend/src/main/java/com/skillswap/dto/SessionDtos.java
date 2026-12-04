// para crear,actualizar y obtener sesiones
package com.skillswap.dto;

import com.skillswap.entity.SessionModality;
import com.skillswap.entity.SessionStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class SessionDtos {

        public record CreateSessionRequest(
                        @NotNull(message = "La solicitud de intercambio es obligatoria") Long swapRequestId,

                        @NotNull(message = "La fecha y hora son obligatorias") LocalDateTime scheduledAt,

                        @NotNull @Min(value = 15, message = "La duración mínima es de 15 minutos") Integer durationMinutes,

                        SessionModality modality,

                        String meetingLink,
                        String notes) {
        }

        public record UpdateSessionStatusRequest(
                        @NotNull(message = "El estado es obligatorio") SessionStatus status) {
        }

        public record SessionResponse(
                        Long id,
                        Long swapRequestId,
                        String skillTitle,
                        String requesterName,
                        String providerName,
                        LocalDateTime scheduledAt,
                        Integer durationMinutes,
                        SessionModality modality,
                        String meetingLink,
                        String notes,
                        SessionStatus status,
                        LocalDateTime createdAt) {
        }
}
