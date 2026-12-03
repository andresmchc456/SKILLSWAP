package com.skillswap.service;

import com.skillswap.dto.ReviewDtos;
import com.skillswap.entity.*;
import com.skillswap.exception.BadRequestException;
import com.skillswap.repository.ReviewRepository;
import com.skillswap.repository.SessionRepository;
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
class ReviewServiceTest {

    @Mock private ReviewRepository reviewRepository;
    @Mock private SessionRepository sessionRepository;
    @Mock private UserService userService;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void create_sessionNotCompleted_throwsBadRequest() {
        User author = User.builder().id(1L).email("laura@skillswap.dev").build();
        Session session = Session.builder().id(20L).status(SessionStatus.SCHEDULED).build();

        when(userService.findByEmail("laura@skillswap.dev")).thenReturn(author);
        when(sessionRepository.findById(20L)).thenReturn(Optional.of(session));

        var request = new ReviewDtos.CreateReviewRequest(20L, 5, "Excelente");
        assertThrows(BadRequestException.class, () -> reviewService.create("laura@skillswap.dev", request));
    }

    @Test
    void create_duplicateReview_throwsBadRequest() {
        User author = User.builder().id(1L).email("laura@skillswap.dev").build();
        User provider = User.builder().id(2L).email("carlos@skillswap.dev").build();
        SwapRequest swap = SwapRequest.builder().requester(author).provider(provider).build();
        Session session = Session.builder().id(20L).swapRequest(swap).status(SessionStatus.COMPLETED).build();

        when(userService.findByEmail("laura@skillswap.dev")).thenReturn(author);
        when(sessionRepository.findById(20L)).thenReturn(Optional.of(session));
        when(reviewRepository.existsBySessionIdAndAuthorId(20L, 1L)).thenReturn(true);

        var request = new ReviewDtos.CreateReviewRequest(20L, 5, "Repetido");
        assertThrows(BadRequestException.class, () -> reviewService.create("laura@skillswap.dev", request));
    }

    @Test
    void create_completedSession_savesReview() {
        User author = User.builder().id(1L).name("Laura").email("laura@skillswap.dev").build();
        User provider = User.builder().id(2L).name("Carlos").email("carlos@skillswap.dev").build();
        Skill skill = Skill.builder().id(3L).title("Figma").build();
        SwapRequest swap = SwapRequest.builder().requester(author).provider(provider).requestedSkill(skill).build();
        Session session = Session.builder().id(20L).swapRequest(swap).status(SessionStatus.COMPLETED).build();

        Review saved = Review.builder()
                .id(99L).session(session).author(author).targetUser(provider).rating(5).comment("Muy claro")
                .build();

        when(userService.findByEmail("laura@skillswap.dev")).thenReturn(author);
        when(sessionRepository.findById(20L)).thenReturn(Optional.of(session));
        when(reviewRepository.existsBySessionIdAndAuthorId(20L, 1L)).thenReturn(false);
        when(reviewRepository.save(any(Review.class))).thenReturn(saved);

        var response = reviewService.create("laura@skillswap.dev",
                new ReviewDtos.CreateReviewRequest(20L, 5, "Muy claro"));

        assertEquals(5, response.rating());
        assertEquals("Carlos", response.targetUserName());
    }
}
