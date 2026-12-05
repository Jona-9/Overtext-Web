# OverText — Entrega Final

Plataforma backend REST de comercio electrónico para streetwear peruano (**Proyecto Final — Marcos de Desarrollo Web, UTP 2026**).

---

## Arquitectura Multicapas (`pe.edu.utp.overtext`)

- `config/` — `SecurityConfig`, `JwtAuthenticationFilter`, `GlobalExceptionHandler`
- `controller/api/` — `AuthController`, `ProductoRestController`, `UsuarioRestController`, `RolRestController`
- `dto/` — `LoginRequest`, `RegisterRequest`, `AuthResponse`, `ProductoRequestDTO`, `ProductoResponseDTO`, `UsuarioRequestDTO`, `UsuarioResponseDTO`, `CategoriaDTO`, `RolDTO`
- `entity/` — `Categoria`, `Producto`, `Rol`, `Usuario`
- `repository/` — `CategoriaRepository`, `ProductoRepository` (Select JPA y Select Nativo), `RolRepository`, `UsuarioRepository`
- `service/` y `service/impl/` — `AuthService`, `JwtService`, `CustomUserDetailsService`, `ProductoService`, `UsuarioService`, `RolService`

---

## Stack Tecnológico

- **Java 17** · **Spring Boot 4.0.8**
- **Spring Security** + **JWT (`jjwt 0.12.6`)** con **cookie `HttpOnly` (`ACCESS_TOKEN`)** y **BCrypt**
- **Spring Data JPA / Hibernate** + **PostgreSQL (Supabase)** con **HikariCP**
- **Bean Validation (`jakarta.validation`)** (`@NotBlank`, `@Size`, `@NotNull`, `@Positive`, `@Email`)

---

## Cómo Ejecutar

1. Colocar el archivo `.env` (con las credenciales de Supabase y `JWT_SECRET`) dentro de `overtext/`.
2. Ejecutar el proyecto:
   ```bash
   cd overtext
   mvn spring-boot:run
   ```
3. Servidor activo en `http://localhost:8080`.

---

## Endpoints Principales

| Módulo | Endpoints |
|---|---|
| **Autenticación (`HttpOnly`)** | `POST /api/auth/register` · `POST /api/auth/login` · `POST /api/auth/logout` |
| **Productos (CRUD + JPA/Nativo + Validaciones)** | `GET /api/productos` · `GET /api/productos/nativos` · `GET /api/productos/buscar?nombre=...` · `GET /api/productos/{id}` · `POST /api/productos` · `PUT /api/productos/{id}` · `DELETE /api/productos/{id}` |
| **Usuarios (CRUD + BCrypt)** | `GET /api/usuarios` · `GET /api/usuarios/{id}` · `POST /api/usuarios` · `PUT /api/usuarios/{id}` · `DELETE /api/usuarios/{id}` |
| **Roles** | `GET /api/roles` |

---

## Recursos del Repositorio

- **Script SQL de tablas y semilla:** `overtext/src/main/resources/schema-supabase.sql`
- **Modelo relacional de la base de datos:** `db-modelo-relacional/modelo-relacional-supabase.jpg`
- **Indicaciones del documento Word (Dayro, Karlos y Jhade):** `DOCUMENTO_INDICACIONES.md`
