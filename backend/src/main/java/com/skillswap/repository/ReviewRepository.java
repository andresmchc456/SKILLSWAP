// Sirve como puente entre la aplicacion y la base de datos para 
package com.skillswap.repository;

import com.skillswap.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsBySessionIdAndAuthorId(Long sessionId, Long authorId);

    @Query("""
                SELECT r FROM Review r
                JOIN FETCH r.author
                JOIN FETCH r.targetUser
                JOIN FETCH r.session s
                JOIN FETCH s.swapRequest sr
                JOIN FETCH sr.requestedSkill
                WHERE r.targetUser.id = :targetUserId
                ORDER BY r.createdAt DESC
            """)
    List<Review> findByTargetUserId(@Param("targetUserId") Long targetUserId);

    @Query("SELECT r.session.id FROM Review r WHERE r.author.id = :authorId")
    List<Long> findReviewedSessionIdsByAuthorId(@Param("authorId") Long authorId);
}
