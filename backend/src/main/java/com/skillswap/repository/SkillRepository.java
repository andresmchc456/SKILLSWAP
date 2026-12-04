// obtener informacion de las skills.
package com.skillswap.repository;

import com.skillswap.entity.Skill;
import com.skillswap.entity.SkillLevel;
import com.skillswap.entity.SkillType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT s FROM Skill s JOIN FETCH s.user JOIN FETCH s.category WHERE s.reported = true ORDER BY s.createdAt DESC")
    List<Skill> findReportedSkills();

    @Query("""
                SELECT s FROM Skill s
                JOIN FETCH s.user
                JOIN FETCH s.category
                WHERE (:categoryId IS NULL OR s.category.id = :categoryId)
                  AND (:type IS NULL OR s.type = :type)
                  AND (:level IS NULL OR s.level = :level)
                  AND (:search = '' OR LOWER(s.title) LIKE LOWER(CONCAT('%', :search, '%'))
                       OR LOWER(s.description) LIKE LOWER(CONCAT('%', :search, '%')))
                ORDER BY s.createdAt DESC
            """)
    List<Skill> searchSkills(
            @Param("categoryId") Long categoryId,
            @Param("type") SkillType type,
            @Param("level") SkillLevel level,
            @Param("search") String search);
}
