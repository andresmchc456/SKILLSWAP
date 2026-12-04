// obtener solicitudes de intercambio
package com.skillswap.dto;

import com.skillswap.entity.SwapStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class SwapRequestDtos {

        public record CreateSwapRequest(
                        @NotNull(message = "La habilidad solicitada es obligatoria") Long requestedSkillId,
                        Long offeredSkillId,
                        String message) {
        }

        public record UpdateSwapStatusRequest(
                        @NotNull(message = "El estado es obligatorio") SwapStatus status) {
        }

        public record SwapRequestResponse(
                        Long id,
                        Long requesterId,
                        String requesterName,
                        Long providerId,
                        String providerName,
                        Long requestedSkillId,
                        String requestedSkillTitle,
                        Long offeredSkillId,
                        String offeredSkillTitle,
                        String message,
                        SwapStatus status,
                        LocalDateTime createdAt,
                        LocalDateTime updatedAt) {
        }
}
