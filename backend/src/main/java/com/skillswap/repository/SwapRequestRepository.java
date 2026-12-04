// obtener informacion de las swap requests.
package com.skillswap.repository;

import com.skillswap.entity.SwapRequest;
import com.skillswap.entity.SwapStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SwapRequestRepository extends JpaRepository<SwapRequest, Long> {

    @Query("""
                SELECT sr FROM SwapRequest sr
                JOIN FETCH sr.requester
                JOIN FETCH sr.provider
                JOIN FETCH sr.requestedSkill rs
                JOIN FETCH rs.category
                LEFT JOIN FETCH sr.offeredSkill os
                WHERE sr.requester.id = :userId OR sr.provider.id = :userId
                ORDER BY sr.createdAt DESC
            """)
    List<SwapRequest> findByUserId(@Param("userId") Long userId);

    long countByProviderIdAndStatus(Long providerId, SwapStatus status);

    long countByRequesterIdAndStatus(Long requesterId, SwapStatus status);
}
