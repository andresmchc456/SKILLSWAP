# SkillSwap

Plataforma full stack de intercambio de habilidades (*skill swapping*) construida con **Spring Boot**, **React + Vite** y **PostgreSQL**, orquestada con **Docker Compose**.

## Arquitectura del Proyecto

```text
skillswap/
├── backend/                  # Spring Boot (Java 21 + Maven)
│   ├── src/main/java/com/skillswap/
│   │   ├── config/           # CORS, Swagger/OpenAPI, SecurityConfig, DataInitializer
│   │   ├── controller/       # Endpoints REST (@RestController)
│   │   ├── dto/              # Request/Response DTOs y validaciones
│   │   ├── entity/           # Entidades JPA (@Entity)
│   │   ├── exception/        # Manejo global de errores (@RestControllerAdvice)
│   │   ├── repository/       # Interfaces JpaRepository
│   │   ├── security/         # Filtro JWT y UserDetailsService
│   │   └── service/          # Lógica de negocio (@Service)
│   ├── src/test/java/com/skillswap/service/ # Pruebas unitarias (JUnit 5 + Mockito)
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                 # React + Vite
│   ├── src/
│   │   ├── api/              # Instancia Axios e interceptores JWT
│   │   ├── components/       # Navbar, SkillCard, Modal reutilizables
│   │   ├── context/          # AuthContext (sesión y rol del usuario)
│   │   ├── pages/            # Login, Dashboard, Habilidades, Solicitudes, Agenda, Perfil, UsuarioPerfil, Admin
│   │   └── routes/           # Rutas públicas y protegidas por rol
│   ├── Dockerfile
│   └── package.json
├── database/
│   └── init.sql              # DDL + datos semilla (categorías y usuarios demo)
├── docs/
│   ├── ARQUITECTURA_Y_MER.md # Diagrama MER, cardinalidades y arquitectura
│   └── SkillSwap.postman_collection.json # Colección Postman v2.1
├── .env.example              # Plantilla de variables de entorno sin secretos
├── docker-compose.yml        # Orquestación de db, backend y frontend
└── README.md
```

## Requisitos Previos

- **Docker** y **Docker Compose** (recomendado para ejecutar todo el stack sin instalar Java, Maven ni PostgreSQL en local).
- *(Opcional para desarrollo local)*: Node.js 22+ y Java 21 + Maven 3.9+.

## Inicio Rápido con Docker Compose

1. Copia `.env.example` a `.env` y ajusta los valores si lo necesitas:
   ```bash
   cp .env.example .env
   ```
2. Levanta los servicios:
   ```bash
   docker compose up --build
   ```
3. Accede a la aplicación:
   - **Frontend:** http://localhost:5173
   - **Backend API:** http://localhost:8080/api
   - **Swagger / OpenAPI:** http://localhost:8080/swagger-ui.html

## Variables de Entorno (`.env.example`)

| Variable | Descripción | Valor de ejemplo |
| :--- | :--- | :--- |
| `POSTGRES_DB` | Nombre de la base de datos PostgreSQL | `skillswap_db` |
| `POSTGRES_USER` | Usuario de conexión a PostgreSQL | `skillswap_user` |
| `POSTGRES_PASSWORD` | Contraseña de PostgreSQL | `change_me_postgres_password` |
| `POSTGRES_PORT` | Puerto expuesto para PostgreSQL | `5432` |
| `SPRING_PROFILES_ACTIVE` | Perfil activo de Spring Boot | `docker` |
| `BACKEND_PORT` | Puerto del servidor Spring Boot | `8080` |
| `DB_HOST` | Host de la base de datos (`db` en Docker) | `db` |
| `DB_PORT` | Puerto interno de la base de datos | `5432` |
| `DB_NAME` | Nombre de la base de datos para el backend | `skillswap_db` |
| `DB_USER` | Usuario de base de datos para el backend | `skillswap_user` |
| `DB_PASSWORD` | Contraseña de base de datos para el backend | `change_me_postgres_password` |
| `JWT_SECRET` | Clave secreta para firmar tokens JWT (mín. 32 caracteres) | `change_me_to_a_long_random_secret_key_at_least_32_chars` |
| `JWT_EXPIRATION_MS` | Tiempo de expiración del token JWT en milisegundos | `86400000` |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos por CORS separados por coma | `http://localhost:5173,http://localhost:3000` |
| `FRONTEND_PORT` | Puerto expuesto para el frontend | `5173` |
| `VITE_API_BASE_URL` | URL base de la API consumida por Axios | `http://localhost:8080/api` |

## Roles y Rutas del Frontend

| Ruta | Acceso | Descripción |
| :--- | :--- | :--- |
| `/login` | Pública (solo sin sesión) | Inicio de sesión y registro de usuarios. |
| `/dashboard` | `ROLE_USER`, `ROLE_ADMIN` | Resumen de métricas, próximas sesiones, historial reciente y publicaciones. |
| `/habilidades` | `ROLE_USER`, `ROLE_ADMIN` | Búsqueda/filtrado, publicación, edición, reporte y solicitud de intercambio. |
| `/solicitudes` | `ROLE_USER`, `ROLE_ADMIN` | Gestión de solicitudes enviadas y recibidas. |
| `/agenda` | `ROLE_USER`, `ROLE_ADMIN` | Agendamiento de sesiones (virtual/presencial) y calificación de sesiones completadas. |
| `/perfil` | `ROLE_USER`, `ROLE_ADMIN` | Edición de perfil personal y visualización de reseñas recibidas. |
| `/usuarios/:id` | `ROLE_USER`, `ROLE_ADMIN` | Perfil público de otro usuario con sus reseñas y habilidades. |
| `/admin` | Solo `ROLE_ADMIN` | Moderación de publicaciones reportadas, consulta de usuarios y gestión de categorías. |

## Usuarios Demo

Todos los usuarios precargados en `database/init.sql` tienen la contraseña: `password`

| Rol | Email | Nombre |
| :--- | :--- | :--- |
| `ROLE_ADMIN` | `admin@skillswap.dev` | Admin SkillSwap |
| `ROLE_USER` | `laura@skillswap.dev` | Laura Méndez |
| `ROLE_USER` | `carlos@skillswap.dev` | Carlos Ruiz |
| `ROLE_USER` | `sofia@skillswap.dev` | Sofía Navarro |

## Entregables y Arquitectura

- **Diagrama MER y Arquitectura:** [docs/ARQUITECTURA_Y_MER.md](docs/ARQUITECTURA_Y_MER.md)
- **Colección de Pruebas Postman:** [docs/SkillSwap.postman_collection.json](docs/SkillSwap.postman_collection.json)

## Pruebas y Desarrollo Local

### Pruebas unitarias del Backend (con Docker Maven)
```bash
docker run --rm -v "${PWD}/backend:/app" -w /app maven:3.9.9-eclipse-temurin-21-alpine mvn test
```

### Frontend en modo desarrollo
```bash
cd frontend
npm install
npm run dev
```
