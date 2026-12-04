// crear la tabla de sesiones en la base de datos

package com.skillswap.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Session {

    @Id // este es el id de la tabla
    @GeneratedValue(strategy = GenerationType.IDENTITY) // sirve para generar el id automaticamente
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // esta clase es una entidad de persistencia
    @JoinColumn(name = "swap_request_id", nullable = false) // este campo es obligatorio
    private SwapRequest swapRequest;// esta clase es una entidad de persistencia

    @Column(name = "scheduled_at", nullable = false) // este campo es obligatorio
    private LocalDateTime scheduledAt;// este campo es obligatorio

    @Column(name = "duration_minutes", nullable = false) // este campo es obligatorio
    @Builder.Default // este campo tiene un valor por defecto
    private Integer durationMinutes = 60;// este campo tiene un valor por defecto

    @Enumerated(EnumType.STRING) // tipo de dato enumeration
    @Column(nullable = false, length = 30) // este campo es obligatorio y tiene una longitud maxima de 30 caracteres
    @Builder.Default
    private SessionModality modality = SessionModality.VIRTUAL;// este campo tiene un valor por defecto

    @Column(name = "meeting_link", length = 500) // este campo es opcional y tiene una longitud maxima de 500 caracteres
    private String meetingLink;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SessionStatus status = SessionStatus.SCHEDULED;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
