// obtener informacion de las sesiones.
package com.skillswap.repository;

import com.skillswap.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SessionRepository extends JpaRepository<Session, Long> {

    @Query("""
                SELECT s FROM Session s
                JOIN FETCH s.swapRequest sr
                JOIN FETCH sr.requester
                JOIN FETCH sr.provider
                JOIN FETCH sr.requestedSkill
                WHERE sr.requester.id = :userId OR sr.provider.id = :userId
                ORDER BY s.scheduledAt ASC
            """)
    List<Session> findByUserId(@Param("userId") Long userId);
}
