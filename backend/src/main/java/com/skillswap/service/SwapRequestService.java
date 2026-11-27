package com.skillswap.service;

import com.skillswap.dto.SwapRequestDtos;
import com.skillswap.entity.Skill;
import com.skillswap.entity.SwapRequest;
import com.skillswap.entity.SwapStatus;
import com.skillswap.entity.User;
import com.skillswap.exception.BadRequestException;
import com.skillswap.exception.ForbiddenException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.SwapRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SwapRequestService {

    private final SwapRequestRepository swapRequestRepository;
    private final SkillRepository skillRepository;
    private final UserService userService;

    public List<SwapRequestDtos.SwapRequestResponse> findMyRequests(String email) {
        User user = userService.findByEmail(email);
        return swapRequestRepository.findByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SwapRequestDtos.SwapRequestResponse create(String email, SwapRequestDtos.CreateSwapRequest request) {
        User requester = userService.findByEmail(email);
        Skill requestedSkill = skillRepository.findById(request.requestedSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Habilidad solicitada no encontrada"));

        if (requestedSkill.getUser().getId().equals(requester.getId())) {
            throw new BadRequestException("No puedes solicitar un intercambio sobre tu propia habilidad");
        }

        Skill offeredSkill = null;
        if (request.offeredSkillId() != null) {
            offeredSkill = skillRepository.findById(request.offeredSkillId())
                    .orElseThrow(() -> new ResourceNotFoundException("Habilidad ofrecida no encontrada"));
            if (!offeredSkill.getUser().getId().equals(requester.getId())) {
                throw new ForbiddenException("Solo puedes ofrecer tus propias habilidades");
            }
        }

        SwapRequest swapRequest = SwapRequest.builder()
                .requester(requester)
                .provider(requestedSkill.getUser())
                .requestedSkill(requestedSkill)
                .offeredSkill(offeredSkill)
                .message(request.message())
                .status(SwapStatus.PENDING)
                .build();

        return toResponse(swapRequestRepository.save(swapRequest));
    }

    @Transactional
    public SwapRequestDtos.SwapRequestResponse updateStatus(
            Long id,
            String email,
            SwapRequestDtos.UpdateSwapStatusRequest request
    ) {
        User user = userService.findByEmail(email);
        SwapRequest swap = swapRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud no encontrada"));

        boolean isRequester = swap.getRequester().getId().equals(user.getId());
        boolean isProvider = swap.getProvider().getId().equals(user.getId());

        if (!isRequester && !isProvider) {
            throw new ForbiddenException("No participas en esta solicitud de intercambio");
        }

        SwapStatus newStatus = request.status();
        if ((newStatus == SwapStatus.ACCEPTED || newStatus == SwapStatus.REJECTED) && !isProvider) {
            throw new ForbiddenException("Solo el proveedor de la habilidad puede aceptar o rechazar la solicitud");
        }
        if (newStatus == SwapStatus.CANCELLED && !isRequester) {
            throw new ForbiddenException("Solo quien envió la solicitud puede cancelarla");
        }

        swap.setStatus(newStatus);
        return toResponse(swapRequestRepository.save(swap));
    }

    private SwapRequestDtos.SwapRequestResponse toResponse(SwapRequest sr) {
        return new SwapRequestDtos.SwapRequestResponse(
                sr.getId(),
                sr.getRequester().getId(),
                sr.getRequester().getName(),
                sr.getProvider().getId(),
                sr.getProvider().getName(),
                sr.getRequestedSkill().getId(),
                sr.getRequestedSkill().getTitle(),
                sr.getOfferedSkill() != null ? sr.getOfferedSkill().getId() : null,
                sr.getOfferedSkill() != null ? sr.getOfferedSkill().getTitle() : null,
                sr.getMessage(),
                sr.getStatus(),
                sr.getCreatedAt(),
                sr.getUpdatedAt()
        );
    }
}
