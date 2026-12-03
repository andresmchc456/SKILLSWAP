# Arquitectura y Modelo Entidad-Relación (MER) — SkillSwap

## 1. Descripción de la Arquitectura

**SkillSwap** implementa una arquitectura cliente-servidor desacoplada en tres capas, orquestada mediante **Docker Compose**:

| Componente | Tecnología | Puerto | Responsabilidad |
| :--- | :--- | :--- | :--- |
| **Frontend (SPA)** | React 19 + Vite + Axios | `5173` (Nginx `80`) | Interfaz de usuario, enrutamiento por rol (`ROLE_USER` / `ROLE_ADMIN`), manejo de sesión JWT e interceptores HTTP. |
| **Backend (API REST)** | Java 21 + Spring Boot 3.4 | `8080` | Lógica de negocio, validaciones (`@Valid`), seguridad stateless con JWT, control de acceso (`@PreAuthorize`) y documentación OpenAPI/Swagger. |
| **Base de Datos** | PostgreSQL 16 | `5432` | Persistencia relacional, integridad referencial (FKs), restricciones `CHECK` y `UNIQUE`, e índices de consulta. |

### Estructura por capas del Backend (`com.skillswap`)
- `config/`: Configuración de seguridad (`SecurityConfig`), CORS (`CorsConfig`), OpenAPI (`OpenApiConfig`) y carga inicial de datos (`DataInitializer`).
- `security/`: Generación/validación de tokens (`JwtService`), filtro de petición (`JwtAuthenticationFilter`) y `CustomUserDetailsService`.
- `entity/`: Entidades JPA mapeadas al esquema PostgreSQL.
- `repository/`: Interfaces `JpaRepository` con consultas JPQL optimizadas (`JOIN FETCH`).
- `dto/`: Objetos `record` inmutables con validaciones Jakarta Bean Validation.
- `service/`: Reglas de negocio y control transaccional (`@Transactional`).
- `controller/`: Endpoints REST bajo `/api/**`.
- `exception/`: Manejo centralizado de errores (`@RestControllerAdvice`).

---

## 2. Diagrama Entidad-Relación (MER)

```mermaid
erDiagram
    USERS ||--o{ SKILLS : "publica (1:N)"
    CATEGORIES ||--o{ SKILLS : "clasifica (1:N)"
    USERS ||--o{ SWAP_REQUESTS : "solicita como requester (1:N)"
    USERS ||--o{ SWAP_REQUESTS : "recibe como provider (1:N)"
    SKILLS ||--o{ SWAP_REQUESTS : "es solicitada (1:N)"
    SKILLS ||--o{ SWAP_REQUESTS : "es ofrecida opcionalmente (1:N)"
    SWAP_REQUESTS ||--o{ SESSIONS : "origina (1:N)"
    SESSIONS ||--o{ REVIEWS : "recibe (1:N)"
    USERS ||--o{ REVIEWS : "escribe como author (1:N)"
    USERS ||--o{ REVIEWS : "recibe como target_user (1:N)"

    USERS {
        bigint id PK
        varchar name
        varchar email UK
        varchar password_hash
        text bio
        varchar location
        text interests
        varchar availability
        varchar preferred_modality
        varchar role
        varchar avatar_url
        timestamp created_at
    }

    CATEGORIES {
        bigint id PK
        varchar name UK
        varchar description
        varchar icon
    }

    SKILLS {
        bigint id PK
        bigint user_id FK
        bigint category_id FK
        varchar title
        text description
        varchar type
        varchar level
        varchar availability
        boolean reported
        text report_reason
        timestamp created_at
    }

    SWAP_REQUESTS {
        bigint id PK
        bigint requester_id FK
        bigint provider_id FK
        bigint requested_skill_id FK
        bigint offered_skill_id FK
        text message
        varchar status
        timestamp created_at
        timestamp updated_at
    }

    SESSIONS {
        bigint id PK
        bigint swap_request_id FK
        timestamp scheduled_at
        int duration_minutes
        varchar modality
        varchar meeting_link
        text notes
        varchar status
        timestamp created_at
    }

    REVIEWS {
        bigint id PK
        bigint session_id FK
        bigint author_id FK
        bigint target_user_id FK
        int puntuacion
        text comentario
        timestamp created_at
    }
```

---

## 3. Justificación de Cardinalidades y Reglas de Integridad

1. **`users` → `skills` (`1:N`):**
   Un usuario puede publicar múltiples habilidades (tanto `OFFER` para enseñar como `SEEK` para aprender), pero cada publicación pertenece a un único usuario propietario (`user_id NOT NULL`).

2. **`categories` → `skills` (`1:N`):**
   Cada categoría agrupa muchas habilidades, y cada habilidad pertenece exactamente a una categoría (`ON DELETE RESTRICT` para evitar eliminar categorías en uso).

3. **`users` → `swap_requests` (`1:N` doble rol):**
   Un usuario puede enviar muchas solicitudes (`requester_id`) y recibir muchas solicitudes (`provider_id`). La regla de negocio impide que `requester_id = provider_id` (no se puede solicitar un intercambio sobre una publicación propia).

4. **`skills` → `swap_requests` (`1:N`):**
   Una habilidad puede recibir múltiples propuestas de intercambio (`requested_skill_id`). Opcionalmente, el solicitante puede vincular una habilidad propia a cambio (`offered_skill_id` nullable).

5. **`swap_requests` → `sessions` (`1:N`):**
   Aunque un intercambio suele concretarse en una sesión, se modela como `1:N` para permitir agendar múltiples sesiones de seguimiento sobre un mismo intercambio aceptado (`status = 'ACCEPTED'`). Si se cancela o no está aceptado, el backend bloquea la creación de sesiones.

6. **`sessions` → `reviews` (`1:N`, máximo 2 por sesión):**
   Una sesión completada (`status = 'COMPLETED'`) permite que cada uno de los dos participantes califique al otro una sola vez, garantizado mediante la restricción `UNIQUE (session_id, author_id)` y `CHECK (author_id <> target_user_id)` con puntuación `BETWEEN 1 AND 5`.
