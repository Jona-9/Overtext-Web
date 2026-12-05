# DOCUMENTO_INDICACIONES.md — Guía del Documento Word (Proyecto Final OverText)

> **Rama oficial:** `testing` (`git checkout testing && git pull origin testing`)  
> **Responsables del documento Word:** **Dayro · Karlos · Jhade**  
> **Base única:** Puntos solicitados en `ProyectoFinal.pdf` (Secciones **1.1 Objetivos**, **1.2 Puntos para considerar en su Proyecto Final** y **Bibliografía**).

---

## 1. Dónde Encontrar Cada Recurso en `Overtext-Web/`

| Punto de `ProyectoFinal.pdf` | Ruta exacta en el proyecto |
|---|---|
| **Modelo de base de datos** (imagen Supabase, 4 tablas) | `db-modelo-relacional/modelo-relacional-supabase.jpg` |
| **Script de las tablas de base de datos** (DDL + semilla) | `overtext/src/main/resources/schema-supabase.sql` |
| **Arquitectura multicapas** (`Config`, `Controller`, `DTO`, `Entity`, `Repository`, `Service`, `ServiceImpl`) | `overtext/src/main/java/pe/edu/utp/overtext/` |
| **CRUD (`GET`, `POST`, `PUT`, `DELETE`) y validaciones en `POST` y `GET`** | `overtext/src/main/java/pe/edu/utp/overtext/controller/api/ProductoRestController.java`<br>`overtext/src/main/java/pe/edu/utp/overtext/controller/api/UsuarioRestController.java` |
| **Select con JPA y Select Nativo** | `overtext/src/main/java/pe/edu/utp/overtext/repository/ProductoRepository.java` |
| **DTO con `@Size`, `@Email`, `@NotNull`, `@Positive`, `@NotBlank`** | `overtext/src/main/java/pe/edu/utp/overtext/dto/ProductoRequestDTO.java` |
| **Login con `HttpOnly`** | `overtext/src/main/java/pe/edu/utp/overtext/controller/api/AuthController.java`<br>`overtext/src/main/java/pe/edu/utp/overtext/config/SecurityConfig.java`<br>`overtext/src/main/java/pe/edu/utp/overtext/config/JwtAuthenticationFilter.java` |

---

## 2. Cómo Levantar el Proyecto para Sacar las Capturas

1. Verificar que esté el archivo `overtext/.env` en tu equipo (pedirlo por interno si no lo tienes).
2. Levantar `OvertextApplication.java` desde IntelliJ (o con `cd overtext && mvn spring-boot:run`).
3. El servidor corre en **`http://localhost:8080`**.

**Credenciales de prueba (se envía la contraseña normal, nunca el hash):**
- `admin@overtext.pe` / **`Admin123!`**
- `cliente@overtext.pe` / **`Cliente123!`**

---

## 3. Regla Obligatoria para Cada Captura en el Word

Debajo de **cada imagen** de ejecución en Postman o cURL debe ir:
1. **Pie de figura:** `Figura N. <Título>. Fuente: elaboración propia.`
2. **Breve comentario/explicación (2 a 4 líneas)** indicando:
   - Qué **endpoint y verbo HTTP** se ejecutó.
   - Qué **datos o parámetros** se enviaron (JSON del body, ID/parámetro o cookie `HttpOnly`).
   - Qué **respuesta** devolvió el servidor (código HTTP y resultado).

**Ejemplo de comentario debajo de una captura:**
> *Figura 5. Validación en GET con ID negativo (`GET /api/productos/-5`). Fuente: elaboración propia.*  
> En esta prueba se ejecutó el endpoint `GET /api/productos/-5` enviando la cookie de sesión `ACCESS_TOKEN` (`HttpOnly`). Al enviarse un ID negativo, la validación `@Positive` del controlador rechazó la solicitud y el servidor respondió `HTTP 400 Bad Request` con el mensaje `"El ID debe ser positivo"`.

---

## 4. Cómo Ejecutar las APIs (Dos Opciones: Postman o cURL)

Pueden sacar las capturas en **Postman** o en **cURL** (o combinar ambas). Como el login usa **cookie `HttpOnly` (`ACCESS_TOKEN`)**, en ninguno de los dos casos se copia ni pega el token en `Authorization: Bearer`.

### Opción A — En Postman (automático, sin copiar ni pegar JWT)
1. Ejecutar primero **`POST http://localhost:8080/api/auth/login`** (Body → `raw` → `JSON`) con:
   ```json
   {
     "email": "admin@overtext.pe",
     "password": "Admin123!"
   }
   ```
2. Postman recibe `Set-Cookie: ACCESS_TOKEN=...; HttpOnly; SameSite=Strict` y **guarda la cookie automáticamente**. Puedes verla en la pestaña **Cookies** (en la parte de respuesta).
3. Sin tocar la pestaña `Authorization`, ejecuta cualquier otro endpoint (`GET /api/productos`, `GET /api/productos/nativos`, `GET /api/productos/-5`, `POST`, `PUT`, `DELETE`, `GET /api/usuarios`): **Postman envía la cookie `ACCESS_TOKEN` automáticamente en cada petición**.
4. Ejemplos de Body JSON listos para copiar en Postman:
   - **`POST /api/auth/register`** (nuevo usuario, se cifra con BCrypt):
     ```json
     {
       "email": "nuevo@overtext.pe",
       "password": "MiClave2026",
       "nombre": "Nuevo Cliente"
     }
     ```
   - **`POST /api/productos` válido (`201 Created`)** y **`PUT /api/productos/{id}` (`200 OK`)**:
     ```json
     {
       "codigo": "PROD-FINAL-01",
       "nombre": "Short Oversized Edición Final",
       "slogan": "Estilo streetwear peruano",
       "descripcion": "Creado desde Postman con cookie HttpOnly",
       "precio": 59.90,
       "precioPack": 45.00,
       "stock": 15,
       "imagenPrincipal": "/assets/img/catalogo/short-negro-1.webp",
       "colorNombre": "Negro",
       "colorHex": "#111111",
       "correoProveedor": "proveedor@overtext.pe",
       "categoriaId": 1
     }
     ```
   - **`POST /api/productos` inválido (`400 Bad Request` — prueba las 5 validaciones):**
     ```json
     {
       "codigo": "",
       "nombre": "A",
       "precio": -10.0,
       "stock": -5,
       "colorNombre": "",
       "colorHex": "",
       "correoProveedor": "correo-invalido",
       "categoriaId": -1
     }
     ```
5. Al ejecutar **`POST http://localhost:8080/api/auth/logout`**, Postman expira/borra la cookie (`Max-Age=0`) y el siguiente `GET` volverá a responder `401 Unauthorized`.
6. **Qué debe verse en cada captura de Postman:** verbo HTTP + URL, pestaña **Body** (cuando es `POST`/`PUT`), código HTTP (`200`, `201`, `204`, `400`, `401`), JSON de respuesta y (en el Login) la pestaña **Cookies** mostrando `HttpOnly`.

### Opción B — En cURL (Terminal con archivo `cookies.txt`)

**En Mac / Linux / Git Bash (Windows):**
```bash
# 1. Acceso sin cookie -> 401 Unauthorized
curl -i http://localhost:8080/api/usuarios

# 2. Login y guardar cookie HttpOnly en cookies.txt (-c)
U=http://localhost:8080/api/auth/login
D='{"email":"admin@overtext.pe","password":"Admin123!"}'
curl -i -c cookies.txt -H "Content-Type: application/json" -d "$D" "$U"

# 3. Ver cookies.txt (debe mostrar #HttpOnly_localhost y ACCESS_TOKEN)
cat cookies.txt

# 4. Ejecutar APIs enviando cookies.txt automáticamente (-b)
curl -i -b cookies.txt http://localhost:8080/api/usuarios
curl -i -b cookies.txt http://localhost:8080/api/productos
curl -i -b cookies.txt http://localhost:8080/api/productos/nativos
curl -i -b cookies.txt http://localhost:8080/api/productos/-5

# 5. Cerrar sesión (Max-Age=0) y verificar bloqueo posterior (401)
curl -i -b cookies.txt -c cookies.txt -X POST http://localhost:8080/api/auth/logout
curl -i -b cookies.txt http://localhost:8080/api/usuarios
```

**En Windows (CMD / PowerShell con `curl.exe`):**
```cmd
:: Login y guardar cookie HttpOnly en cookies.txt
curl.exe -i -c cookies.txt -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"email\":\"admin@overtext.pe\",\"password\":\"Admin123!\"}"

:: Ver cookies.txt
type cookies.txt

:: Enviar cookie automáticamente a endpoints protegidos
curl.exe -i -b cookies.txt http://localhost:8080/api/usuarios
curl.exe -i -b cookies.txt http://localhost:8080/api/productos
curl.exe -i -b cookies.txt http://localhost:8080/api/productos/nativos
curl.exe -i -b cookies.txt http://localhost:8080/api/productos/-5

:: Cerrar sesión y confirmar bloqueo (401)
curl.exe -i -b cookies.txt -c cookies.txt -X POST http://localhost:8080/api/auth/logout
curl.exe -i -b cookies.txt http://localhost:8080/api/usuarios
```
---

## 5. División del Documento Word: Dayro, Karlos y Jhade

Cada integrante cubre los puntos asignados de `ProyectoFinal.pdf` y entrega sus capturas junto con sus comentarios explicativos para armar el Word final.

### 1) DAYRO
**Puntos de `ProyectoFinal.pdf` a desarrollar:**
- **Descripción para entender de qué se trata el Sistema:** explicar qué es OverText (plataforma e-commerce de streetwear peruano) y qué gestiona el backend (`categoria`, `producto`, `rol`, `usuario`).
- **El modelo de base de datos:** insertar `db-modelo-relacional/modelo-relacional-supabase.jpg` y agregar su comentario explicando las 4 tablas y las 2 relaciones FK (`producto.categoria_id → categoria.id`, `usuario.rol_id → rol.id`).
- **El script de las tablas de base de datos:** copiar las sentencias SQL de `overtext/src/main/resources/schema-supabase.sql` y agregar un breve comentario de las tablas, restricciones y semilla.
- **Arquitectura multicapas (`Controlador`, `Entity`, `Services`/`ServiceImpl`, `Repository`, `Config`, `DTO`):**
  - Captura `01-arquitectura-multicapas.png` del árbol de paquetes en IntelliJ (`pe.edu.utp.overtext`) con explicación breve de cada una de las 6 capas.
  - Captura `02-conexion-postgres-supabase.png` de las tablas en Supabase (`producto` y `usuario`) con su explicación.

---

### 2) KARLOS
**Puntos de `ProyectoFinal.pdf` a desarrollar:**
- **Select con JPA y Select Nativo:**
  - Mostrar el código de `ProductoRepository.java` (`findByActivoTrue()` y `listarProductosDisponiblesNativo()` con `nativeQuery = true`).
  - Captura `03-select-jpa-y-nativo.png`: ejecución en Postman/cURL de `GET /api/productos` (JPA, `200 OK`) y `GET /api/productos/nativos` (Nativo, `200 OK`), con comentario de qué consulta se ejecuta y qué devuelve.
- **DTO con Validaciones (`@Size`, `@Email`, `@NotNull`, `@Positive`, `@NotBlank`):**
  - Captura `04-dto-validaciones.png` de `ProductoRequestDTO.java` destacando las 5 anotaciones + breve tabla explicativa.
- **Controlador con validaciones en el `POST` y el `GET`:**
  - Captura `05-validacion-get-400.png`: ejecución de `GET /api/productos/1` (`200 OK`) y `GET /api/productos/-5` (`400 Bad Request` por `@Positive`), con explicación de lo enviado y devuelto.
  - Captura `06-validacion-post-400.png`: ejecución de `POST /api/productos` con campos inválidos (`codigo` vacío, `nombre` `"A"`, `precio` `-10`, `correoProveedor` `"invalido"`) → `400 Bad Request` mostrando los errores en JSON, con su explicación.
- **CRUD (`GET`, `POST`, `PUT`, `DELETE`):**
  - Captura `07-crud-post-201.png`: ejecución de `POST /api/productos` válido → `201 Created`, comentando los datos enviados y el ID creado.
  - Captura `08-crud-put-200-delete-204.png`: ejecución de `PUT /api/productos/{id}` (`200 OK`) y `DELETE /api/productos/{id}` (`204 No Content`), explicando cada petición y respuesta.

---

### 3) JHADE
**Puntos de `ProyectoFinal.pdf` a desarrollar:**
- **Login con `HttpOnly` e imágenes de ejecución en Postman o cURL:**
  - Explicar brevemente cómo funciona el login con cookie `HttpOnly` (`AuthController`, `SecurityConfig`, `JwtAuthenticationFilter`).
  - Captura `09-acceso-sin-cookie-401.png`: `GET /api/usuarios` sin cookie → `401 Unauthorized` (explicando que sin autenticación se bloquea el acceso).
  - Captura `10-register-201.png`: `POST /api/auth/register` creando un usuario nuevo → `201 Created` (explicando que la contraseña se envía normal y se guarda encriptada con BCrypt en la BD).
  - Captura `11-login-httponly-200.png`: `POST /api/auth/login` en cURL (`-i -c cookies.txt`) o Postman → `200 OK` mostrando `Set-Cookie: ACCESS_TOKEN=...; HttpOnly; SameSite=Strict`.
  - Captura `12-cookies-txt.png`: contenido de `cookies.txt` (`cat cookies.txt`) o pestaña **Cookies** de Postman destacando `HttpOnly` y `ACCESS_TOKEN`, con explicación.
  - Captura `13-acceso-con-cookie-200.png`: `GET /api/usuarios` enviando `-b cookies.txt` → `200 OK`, con explicación.
  - Captura `14-logout-y-bloqueo-401.png`: `POST /api/auth/logout` (`Max-Age=0`) y reintento `GET /api/usuarios` → `401 Unauthorized`, con explicación.
- **Estructura y armado final del Word (`.docx`) según `ProyectoFinal.pdf`:**
  - Portada oficial UTP (tema, integrantes con apellidos y nombres, curso, Lima - Perú, 2026).
  - Índice.
  - Unir las secciones de **Dayro**, **Karlos** y **Jhade** verificando que **cada captura tenga su pie de figura y comentario explicativo**.
  - Bibliografía al final del documento.
