-- crea las tablas y datos semilla para la base de datos skillswap
-- Datos Semilla (PostgreSQL) BD

-- 1. tabla de Usuarios
CREATE TABLE IF NOT EXISTS users (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(100) NOT NULL,
    email               VARCHAR(150) NOT NULL UNIQUE,
    password_hash       VARCHAR(255) NOT NULL,
    bio                 TEXT,
    location            VARCHAR(120),
    interests           TEXT,
    availability        VARCHAR(200),
    preferred_modality  VARCHAR(30) DEFAULT 'VIRTUAL',
    role                VARCHAR(30) NOT NULL DEFAULT 'ROLE_USER',
    avatar_url          VARCHAR(500),
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2 tabla de Categorias 
CREATE TABLE IF NOT EXISTS categories (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(80) NOT NULL UNIQUE,
    description     VARCHAR(255),
    icon            VARCHAR(50)
);

-- 3 Tabla de Habilidades (publicaciones)
CREATE TABLE IF NOT EXISTS skills (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id     BIGINT NOT NULL REFERENCES categories(id) ON DELETE RESTRICT,
    title           VARCHAR(120) NOT NULL,
    description     TEXT NOT NULL,
    type            VARCHAR(20) NOT NULL CHECK (type IN ('OFFER', 'SEEK')),
    level           VARCHAR(20) NOT NULL CHECK (level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),
    availability    VARCHAR(200),
    reported        BOOLEAN NOT NULL DEFAULT FALSE,
    report_reason   TEXT,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 4 Tabla de Solicitudes de intercambio
CREATE TABLE IF NOT EXISTS swap_requests (
    id                  BIGSERIAL PRIMARY KEY,
    requester_id        BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    provider_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    requested_skill_id  BIGINT NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    offered_skill_id    BIGINT REFERENCES skills(id) ON DELETE SET NULL,
    message             TEXT,
    status              VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                        CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED', 'COMPLETED')),
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 5 Tabla de Sesiones (intercambios)
CREATE TABLE IF NOT EXISTS sessions (
    id                  BIGSERIAL PRIMARY KEY,
    swap_request_id     BIGINT NOT NULL REFERENCES swap_requests(id) ON DELETE CASCADE,
    scheduled_at        TIMESTAMP NOT NULL,
    duration_minutes    INTEGER NOT NULL DEFAULT 60,
    modality            VARCHAR(30) NOT NULL DEFAULT 'VIRTUAL'
                        CHECK (modality IN ('VIRTUAL', 'IN_PERSON')),
    meeting_link        VARCHAR(500),
    notes               TEXT,
    status              VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED'
                        CHECK (status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED')),
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 6. Tabla de Calificaciones / Reseñas
CREATE TABLE IF NOT EXISTS reviews (
    id BIGSERIAL PRIMARY KEY,
    puntuacion INT NOT NULL CHECK (puntuacion BETWEEN 1 AND 5),
    comentario TEXT,
    session_id BIGINT NOT NULL REFERENCES sessions(id) ON DELETE CASCADE,
    author_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    target_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_review_per_session_author UNIQUE (session_id, author_id),
    CONSTRAINT chk_no_self_review CHECK (author_id <> target_user_id)
);

-- 7. Tabla de Usuarios (demo)
CREATE INDEX IF NOT EXISTS idx_skills_user ON skills(user_id);
CREATE INDEX IF NOT EXISTS idx_skills_category ON skills(category_id);
CREATE INDEX IF NOT EXISTS idx_swap_requester ON swap_requests(requester_id);
CREATE INDEX IF NOT EXISTS idx_swap_provider ON swap_requests(provider_id);
CREATE INDEX IF NOT EXISTS idx_sessions_swap ON sessions(swap_request_id);

-- Datos Semilla: Categorías
INSERT INTO categories (name, description, icon) VALUES
    ('Programación', 'Desarrollo web, móvil, backend, bases de datos y DevOps', 'code'),
    ('Idiomas', 'Práctica conversacional, gramática y preparación de exámenes', 'languages'),
    ('Diseño UX/UI', 'Figma, prototipado, diseño de interfaces y experiencia de usuario', 'palette'),
    ('Música', 'Guitarra, piano, teoría musical y producción de audio', 'music'),
    ('Marketing Digital', 'SEO, redes sociales, analítica y estrategia de contenidos', 'megaphone'),
    ('Cocina', 'Repostería, cocina internacional y técnicas culinarias', 'utensils')
ON CONFLICT (name) DO NOTHING;


-- Datos Semilla: Usuarios Demo
-- Contraseña para todos los usuarios demo: password
-- Hash BCrypt estándar ($2a$10$...)

-- 8. Tabla de Usuarios 
INSERT INTO users (name, email, password_hash, bio, location, role, avatar_url) VALUES
    (
        'Admin SkillSwap',
        'admin@skillswap.dev',
        '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
        'Administrador de la plataforma SkillSwap.',
        'Madrid, España',
        'ROLE_ADMIN',
        'https://api.dicebear.com/7.x/avataaars/svg?seed=Admin'
    ),
    (
        'Laura Méndez',
        'laura@skillswap.dev',
        '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
        'Desarrolladora Full Stack apasionada por Java, React y aprender inglés.',
        'Bogotá, Colombia',
        'ROLE_USER',
        'https://api.dicebear.com/7.x/avataaars/svg?seed=Laura'
    ),
    (
        'Carlos Ruiz',
        'carlos@skillswap.dev',
        '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
        'Diseñador UX/UI y guitarrista aficionado buscando aprender Spring Boot.',
        'Ciudad de México, México',
        'ROLE_USER',
        'https://api.dicebear.com/7.x/avataaars/svg?seed=Carlos'
    ),
    (
        'Sofía Navarro',
        'sofia@skillswap.dev',
        '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
        'Profesora de inglés certificado y entusiasta del marketing digital.',
        'Buenos Aires, Argentina',
        'ROLE_USER',
        'https://api.dicebear.com/7.x/avataaars/svg?seed=Sofia'
    )
ON CONFLICT (email) DO NOTHING;


-- Datos Semilla: Habilidades
INSERT INTO skills (user_id, category_id, title, description, type, level)
SELECT u.id, c.id, 'Spring Boot & APIs REST', 'Enseño arquitectura limpia con Spring Boot, JPA y seguridad JWT.', 'OFFER', 'ADVANCED'
FROM users u, categories c WHERE u.email = 'laura@skillswap.dev' AND c.name = 'Programación';

INSERT INTO skills (user_id, category_id, title, description, type, level)
SELECT u.id, c.id, 'Inglés Conversacional B2-C1', 'Busco practicar conversación fluida para entrevistas técnicas.', 'SEEK', 'INTERMEDIATE'
FROM users u, categories c WHERE u.email = 'laura@skillswap.dev' AND c.name = 'Idiomas';

INSERT INTO skills (user_id, category_id, title, description, type, level)
SELECT u.id, c.id, 'Diseño de Interfaces en Figma', 'Puedo enseñarte Design Systems, Auto Layout y prototipado interactivo.', 'OFFER', 'ADVANCED'
FROM users u, categories c WHERE u.email = 'carlos@skillswap.dev' AND c.name = 'Diseño UX/UI';

INSERT INTO skills (user_id, category_id, title, description, type, level)
SELECT u.id, c.id, 'Guitarra Acústica desde cero', 'Clases prácticas de acordes, ritmo y fingerpicking.', 'OFFER', 'INTERMEDIATE'
FROM users u, categories c WHERE u.email = 'carlos@skillswap.dev' AND c.name = 'Música';

INSERT INTO skills (user_id, category_id, title, description, type, level)
SELECT u.id, c.id, 'Inglés para Negocios y Tech', 'Sesiones personalizadas de pronunciación, vocabulario técnico y fluency.', 'OFFER', 'ADVANCED'
FROM users u, categories c WHERE u.email = 'sofia@skillswap.dev' AND c.name = 'Idiomas';

INSERT INTO skills (user_id, category_id, title, description, type, level)
SELECT u.id, c.id, 'React con Vite y Tailwind', 'Quiero aprender a construir interfaces modernas en React.', 'SEEK', 'BEGINNER'
FROM users u, categories c WHERE u.email = 'sofia@skillswap.dev' AND c.name = 'Programación';


-- Datos Semilla: Solicitudes de Intercambio y Agenda
INSERT INTO swap_requests (requester_id, provider_id, requested_skill_id, offered_skill_id, message, status)
SELECT
    laura.id,
    sofia.id,
    req_skill.id,
    off_skill.id,
    'Hola Sofía, me encantaría practicar inglés técnico contigo a cambio de mentoría en Spring Boot.',
    'ACCEPTED'
FROM users laura, users sofia, skills req_skill, skills off_skill
WHERE laura.email = 'laura@skillswap.dev'
  AND sofia.email = 'sofia@skillswap.dev'
  AND req_skill.user_id = sofia.id AND req_skill.type = 'OFFER'
  AND off_skill.user_id = laura.id AND off_skill.type = 'OFFER'
LIMIT 1;

INSERT INTO swap_requests (requester_id, provider_id, requested_skill_id, offered_skill_id, message, status)
SELECT
    carlos.id,
    laura.id,
    req_skill.id,
    off_skill.id,
    'Hola Laura, ¿intercambiamos sesiones de Figma por introducción a Spring Boot?',
    'PENDING'
FROM users carlos, users laura, skills req_skill, skills off_skill
WHERE carlos.email = 'carlos@skillswap.dev'
  AND laura.email = 'laura@skillswap.dev'
  AND req_skill.user_id = laura.id AND req_skill.type = 'OFFER'
  AND off_skill.user_id = carlos.id AND off_skill.title LIKE 'Diseño%'
LIMIT 1;

INSERT INTO sessions (swap_request_id, scheduled_at, duration_minutes, meeting_link, notes, status)
SELECT
    sr.id,
    CURRENT_TIMESTAMP + INTERVAL '2 days',
    60,
    'https://meet.jit.si/skillswap-demo-session-1',
    'Primera sesión de intercambio: 30 min inglés + 30 min Spring Boot.',
    'SCHEDULED'
FROM swap_requests sr
WHERE sr.status = 'ACCEPTED'
LIMIT 1;
