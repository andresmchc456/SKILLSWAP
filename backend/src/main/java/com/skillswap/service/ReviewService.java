package com.skillswap.service;

import com.skillswap.dto.ReviewDtos;
import com.skillswap.entity.Review;
import com.skillswap.entity.Session;
import com.skillswap.entity.SessionStatus;
import com.skillswap.entity.SwapRequest;
import com.skillswap.entity.User;
import com.skillswap.exception.BadRequestException;
import com.skillswap.exception.ForbiddenException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.repository.ReviewRepository;
import com.skillswap.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final SessionRepository sessionRepository;
    private final UserService userService;

    @Transactional
    public ReviewDtos.ReviewResponse create(String email, ReviewDtos.CreateReviewRequest request) {
        User author = userService.findByEmail(email);
        Session session = sessionRepository.findById(request.sessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Sesión no encontrada"));

        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new BadRequestException("Solo puedes calificar una sesión que esté marcada como completada");
        }

        SwapRequest swap = session.getSwapRequest();
        boolean isRequester = swap.getRequester().getId().equals(author.getId());
        boolean isProvider = swap.getProvider().getId().equals(author.getId());

        if (!isRequester && !isProvider) {
            throw new ForbiddenException("No participaste en esta sesión");
        }

        if (reviewRepository.existsBySessionIdAndAuthorId(session.getId(), author.getId())) {
            throw new BadRequestException("Ya calificaste esta sesión anteriormente");
        }

        User targetUser = isRequester ? swap.getProvider() : swap.getRequester();

        Review review = Review.builder()
                .session(session)
                .author(author)
                .targetUser(targetUser)
                .rating(request.rating())
                .comment(request.comment())
                .build();

        return toResponse(reviewRepository.save(review));
    }

    public ReviewDtos.UserReviewsSummary getUserReviews(Long userId) {
        List<ReviewDtos.ReviewResponse> reviews = reviewRepository.findByTargetUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();

        double average = reviews.stream()
                .mapToInt(ReviewDtos.ReviewResponse::rating)
                .average()
                .orElse(0.0);

        double roundedAverage = Math.round(average * 10.0) / 10.0;

        return new ReviewDtos.UserReviewsSummary(userId, roundedAverage, reviews.size(), reviews);
    }

    public List<Long> getMyReviewedSessionIds(String email) {
        User user = userService.findByEmail(email);
        return reviewRepository.findReviewedSessionIdsByAuthorId(user.getId());
    }

    private ReviewDtos.ReviewResponse toResponse(Review r) {
        return new ReviewDtos.ReviewResponse(
                r.getId(),
                r.getSession().getId(),
                r.getSession().getSwapRequest().getRequestedSkill().getTitle(),
                r.getAuthor().getId(),
                r.getAuthor().getName(),
                r.getAuthor().getAvatarUrl(),
                r.getTargetUser().getId(),
                r.getTargetUser().getName(),
                r.getRating(),
                r.getComment(),
                r.getCreatedAt()
        );
    }
}
