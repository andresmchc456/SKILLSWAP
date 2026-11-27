# SkillSwap

Plataforma full stack de intercambio de habilidades (*skill swapping*) construida con **Spring Boot**, **React + Vite** y **PostgreSQL**, orquestada con **Docker Compose**.

## Arquitectura del Proyecto

```text
skillswap/
├── backend/                  # Spring Boot (Java 17/21 + Maven)
│   ├── src/main/java/com/skillswap/
│   │   ├── config/           # CORS, Swagger/OpenAPI, SecurityConfig
│   │   ├── controller/       # Endpoints REST (@RestController)
│   │   ├── dto/              # Request/Response DTOs y validaciones
│   │   ├── entity/           # Entidades JPA (@Entity)
│   │   ├── exception/        # Manejo global de errores (@RestControllerAdvice)
│   │   ├── repository/       # Interfaces JpaRepository
│   │   ├── security/         # Filtro JWT y UserDetailsService
│   │   └── service/          # Lógica de negocio (@Service)
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                 # React + Vite
│   ├── src/
│   │   ├── api/              # Instancia Axios e interceptores JWT
│   │   ├── components/       # Navbar, tarjetas, modales reutilizables
│   │   ├── context/          # AuthContext (sesión y rol del usuario)
│   │   ├── pages/            # Login, Dashboard, Habilidades, Solicitudes, Agenda, Perfil
│   │   └── routes/           # Rutas públicas y protegidas por rol
│   ├── Dockerfile
│   └── package.json
├── database/
│   └── init.sql              # DDL + datos semilla (categorías y usuarios demo)
├── .env.example              # Plantilla de variables de entorno sin secretos
├── docker-compose.yml        # Orquestación de db, backend y frontend
└── README.md
```

## Inicio Rápido con Docker Compose

1. Copia `.env.example` a `.env` y ajusta las variables si es necesario:
   ```bash
   cp .env.example .env
   ```
2. Levanta los servicios:
   ```bash
   docker compose up --build
   ```
3. Accede a la aplicación:
   - **Frontend**: http://localhost:5173
   - **Backend API**: http://localhost:8080/api
   - **Swagger / OpenAPI**: http://localhost:8080/swagger-ui.html

## Usuarios Demo

Todos los usuarios precargados en `database/init.sql` tienen la contraseña: `password`

| Rol | Email | Nombre |
| :--- | :--- | :--- |
| `ROLE_ADMIN` | `admin@skillswap.dev` | Admin SkillSwap |
| `ROLE_USER` | `laura@skillswap.dev` | Laura Méndez |
| `ROLE_USER` | `carlos@skillswap.dev` | Carlos Ruiz |
| `ROLE_USER` | `sofia@skillswap.dev` | Sofía Navarro |

## Desarrollo Local

### Backend
```bash
cd backend
mvn spring-boot:run
```

### Frontend
```bash
cd frontend
npm install
npm run dev
```
