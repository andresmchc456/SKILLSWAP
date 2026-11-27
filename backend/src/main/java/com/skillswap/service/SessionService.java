package com.skillswap.service;

import com.skillswap.dto.SessionDtos;
import com.skillswap.entity.Session;
import com.skillswap.entity.SessionModality;
import com.skillswap.entity.SessionStatus;
import com.skillswap.entity.SwapRequest;
import com.skillswap.entity.SwapStatus;
import com.skillswap.entity.User;
import com.skillswap.exception.BadRequestException;
import com.skillswap.exception.ForbiddenException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.repository.SessionRepository;
import com.skillswap.repository.SwapRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;
    private final SwapRequestRepository swapRequestRepository;
    private final UserService userService;

    public List<SessionDtos.SessionResponse> findMySessions(String email) {
        User user = userService.findByEmail(email);
        return sessionRepository.findByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SessionDtos.SessionResponse create(String email, SessionDtos.CreateSessionRequest request) {
        User user = userService.findByEmail(email);
        SwapRequest swap = swapRequestRepository.findById(request.swapRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud de intercambio no encontrada"));

        boolean isParticipant = swap.getRequester().getId().equals(user.getId())
                || swap.getProvider().getId().equals(user.getId());
        if (!isParticipant) {
            throw new ForbiddenException("No puedes agendar sesiones para un intercambio ajeno");
        }

        if (swap.getStatus() != SwapStatus.ACCEPTED) {
            throw new BadRequestException("Solo se pueden agendar sesiones sobre intercambios aceptados");
        }

        Session session = Session.builder()
                .swapRequest(swap)
                .scheduledAt(request.scheduledAt())
                .durationMinutes(request.durationMinutes())
                .modality(request.modality() != null ? request.modality() : SessionModality.VIRTUAL)
                .meetingLink(request.meetingLink())
                .notes(request.notes())
                .status(SessionStatus.SCHEDULED)
                .build();

        return toResponse(sessionRepository.save(session));
    }

    @Transactional
    public SessionDtos.SessionResponse updateStatus(
            Long id,
            String email,
            SessionDtos.UpdateSessionStatusRequest request
    ) {
        User user = userService.findByEmail(email);
        Session session = sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sesión no encontrada"));

        SwapRequest swap = session.getSwapRequest();
        boolean isParticipant = swap.getRequester().getId().equals(user.getId())
                || swap.getProvider().getId().equals(user.getId());
        if (!isParticipant) {
            throw new ForbiddenException("No tienes permisos sobre esta sesión");
        }

        session.setStatus(request.status());
        return toResponse(sessionRepository.save(session));
    }

    private SessionDtos.SessionResponse toResponse(Session s) {
        return new SessionDtos.SessionResponse(
                s.getId(),
                s.getSwapRequest().getId(),
                s.getSwapRequest().getRequestedSkill().getTitle(),
                s.getSwapRequest().getRequester().getName(),
                s.getSwapRequest().getProvider().getName(),
                s.getScheduledAt(),
                s.getDurationMinutes(),
                s.getModality(),
                s.getMeetingLink(),
                s.getNotes(),
                s.getStatus(),
                s.getCreatedAt()
        );
    }
}
