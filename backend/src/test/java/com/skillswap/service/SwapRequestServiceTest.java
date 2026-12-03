package com.skillswap.service;

import com.skillswap.dto.SwapRequestDtos;
import com.skillswap.entity.*;
import com.skillswap.exception.BadRequestException;
import com.skillswap.exception.ForbiddenException;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.SwapRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SwapRequestServiceTest {

    @Mock private SwapRequestRepository swapRequestRepository;
    @Mock private SkillRepository skillRepository;
    @Mock private UserService userService;

    @InjectMocks
    private SwapRequestService swapRequestService;

    @Test
    void create_ownSkill_throwsBadRequest() {
        User user = User.builder().id(1L).email("laura@skillswap.dev").build();
        Skill ownSkill = Skill.builder().id(10L).user(user).title("Java").build();

        when(userService.findByEmail("laura@skillswap.dev")).thenReturn(user);
        when(skillRepository.findById(10L)).thenReturn(Optional.of(ownSkill));

        var request = new SwapRequestDtos.CreateSwapRequest(10L, null, "Quiero aprender");
        assertThrows(BadRequestException.class, () -> swapRequestService.create("laura@skillswap.dev", request));
    }

    @Test
    void create_validSwap_returnsPendingStatus() {
        User requester = User.builder().id(1L).name("Carlos").email("carlos@skillswap.dev").build();
        User provider = User.builder().id(2L).name("Laura").email("laura@skillswap.dev").build();
        Skill requestedSkill = Skill.builder().id(10L).user(provider).title("Java").build();

        SwapRequest saved = SwapRequest.builder()
                .id(100L).requester(requester).provider(provider)
                .requestedSkill(requestedSkill).message("Hola!").status(SwapStatus.PENDING)
                .build();

        when(userService.findByEmail("carlos@skillswap.dev")).thenReturn(requester);
        when(skillRepository.findById(10L)).thenReturn(Optional.of(requestedSkill));
        when(swapRequestRepository.save(any(SwapRequest.class))).thenReturn(saved);

        var response = swapRequestService.create("carlos@skillswap.dev",
                new SwapRequestDtos.CreateSwapRequest(10L, null, "Hola!"));

        assertEquals(SwapStatus.PENDING, response.status());
        assertEquals("Laura", response.providerName());
    }

    @Test
    void updateStatus_acceptByRequester_throwsForbidden() {
        User requester = User.builder().id(1L).email("carlos@skillswap.dev").build();
        User provider = User.builder().id(2L).email("laura@skillswap.dev").build();
        SwapRequest swap = SwapRequest.builder().id(100L).requester(requester).provider(provider).status(SwapStatus.PENDING).build();

        when(userService.findByEmail("carlos@skillswap.dev")).thenReturn(requester);
        when(swapRequestRepository.findById(100L)).thenReturn(Optional.of(swap));

        assertThrows(ForbiddenException.class,
                () -> swapRequestService.updateStatus(100L, "carlos@skillswap.dev",
                        new SwapRequestDtos.UpdateSwapStatusRequest(SwapStatus.ACCEPTED)));
    }
}
