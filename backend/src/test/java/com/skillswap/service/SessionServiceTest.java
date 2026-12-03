package com.skillswap.service;

import com.skillswap.dto.SessionDtos;
import com.skillswap.entity.*;
import com.skillswap.exception.BadRequestException;
import com.skillswap.repository.SessionRepository;
import com.skillswap.repository.SwapRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock private SessionRepository sessionRepository;
    @Mock private SwapRequestRepository swapRequestRepository;
    @Mock private UserService userService;

    @InjectMocks
    private SessionService sessionService;

    @Test
    void create_nonAcceptedSwap_throwsBadRequest() {
        User user = User.builder().id(1L).email("laura@skillswap.dev").build();
        User other = User.builder().id(2L).email("carlos@skillswap.dev").build();
        SwapRequest swap = SwapRequest.builder().id(10L).requester(user).provider(other).status(SwapStatus.PENDING).build();

        when(userService.findByEmail("laura@skillswap.dev")).thenReturn(user);
        when(swapRequestRepository.findById(10L)).thenReturn(Optional.of(swap));

        var request = new SessionDtos.CreateSessionRequest(10L, LocalDateTime.now().plusDays(1), 60, SessionModality.VIRTUAL, null, null);
        assertThrows(BadRequestException.class, () -> sessionService.create("laura@skillswap.dev", request));
    }

    @Test
    void create_acceptedSwap_returnsScheduledSession() {
        User requester = User.builder().id(1L).name("Laura").email("laura@skillswap.dev").build();
        User provider = User.builder().id(2L).name("Carlos").email("carlos@skillswap.dev").build();
        Skill skill = Skill.builder().id(5L).title("Figma").build();
        SwapRequest swap = SwapRequest.builder()
                .id(10L).requester(requester).provider(provider).requestedSkill(skill).status(SwapStatus.ACCEPTED)
                .build();

        LocalDateTime when = LocalDateTime.now().plusDays(2);
        Session saved = Session.builder()
                .id(50L).swapRequest(swap).scheduledAt(when).durationMinutes(60)
                .modality(SessionModality.VIRTUAL).status(SessionStatus.SCHEDULED)
                .build();

        when(userService.findByEmail("laura@skillswap.dev")).thenReturn(requester);
        when(swapRequestRepository.findById(10L)).thenReturn(Optional.of(swap));
        when(sessionRepository.save(any(Session.class))).thenReturn(saved);

        var response = sessionService.create("laura@skillswap.dev",
                new SessionDtos.CreateSessionRequest(10L, when, 60, null, "https://meet.jit.si/test", "Notas"));

        assertEquals(SessionStatus.SCHEDULED, response.status());
        assertEquals(SessionModality.VIRTUAL, response.modality());
    }
}
