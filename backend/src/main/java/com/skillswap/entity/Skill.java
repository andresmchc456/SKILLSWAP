//Esta clase representa una habilidad que un usuario puede ofrecer o buscar
package com.skillswap.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "skills")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Skill {

    @Id // identificador unico de la tabla
    @GeneratedValue(strategy = GenerationType.IDENTITY) // genera el id automaticamente
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // esta clase es una entidad de persistencia
    @JoinColumn(name = "user_id", nullable = false) // este campo es obligatorio
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SkillType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SkillLevel level;

    @Column(length = 200)
    private String availability;

    @Column(nullable = false, columnDefinition = "boolean default false")
    @Builder.Default
    private boolean reported = false;

    @Column(name = "report_reason", columnDefinition = "TEXT")
    private String reportReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
