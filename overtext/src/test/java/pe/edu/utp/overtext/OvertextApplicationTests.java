package pe.edu.utp.overtext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

import jakarta.servlet.http.Cookie;
import pe.edu.utp.overtext.entity.Producto;
import pe.edu.utp.overtext.repository.ProductoRepository;
import pe.edu.utp.overtext.service.AuthService;
import pe.edu.utp.overtext.service.ProductoService;
import pe.edu.utp.overtext.service.RolService;
import pe.edu.utp.overtext.service.UsuarioService;

@SpringBootTest
class OvertextApplicationTests {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private RolService rolService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AuthService authService;

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;
    private Cookie cookieAdmin;

    @BeforeEach
    void setUp() throws Exception {
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
        this.cookieAdmin = iniciarSesionAdmin();
    }

    private Cookie iniciarSesionAdmin() throws Exception {
        String loginJson = """
                {
                    "email": "admin@overtext.pe",
                    "password": "Admin123!"
                }
                """;

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.SET_COOKIE))
                .andReturn();

        String setCookie = loginResult.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        assertThat(setCookie).contains("ACCESS_TOKEN=").contains("HttpOnly");

        String token = setCookie.split(";")[0].substring("ACCESS_TOKEN=".length());
        Cookie cookie = new Cookie("ACCESS_TOKEN", token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        return cookie;
    }

    @Test
    void contextLoads() {
        assertThat(productoRepository).isNotNull();
        assertThat(productoService).isNotNull();
        assertThat(rolService).isNotNull();
        assertThat(usuarioService).isNotNull();
        assertThat(authService).isNotNull();
    }

    @Test
    @DisplayName("Sin cookie HttpOnly, los endpoints protegidos deben retornar HTTP 401")
    void rechazaAccesoSinCookieHttpOnly() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Login con cookie HttpOnly permite acceder a endpoints protegidos y Logout expira la cookie")
    void probarFlujoCompletoLoginAccesoYLogoutHttpOnly() throws Exception {
        mockMvc.perform(get("/api/usuarios")
                        .cookie(cookieAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").exists());

        MvcResult logoutResult = mockMvc.perform(post("/api/auth/logout")
                        .cookie(cookieAdmin))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.SET_COOKIE))
                .andReturn();

        String logoutCookie = logoutResult.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        assertThat(logoutCookie).contains("ACCESS_TOKEN=").contains("Max-Age=0").contains("HttpOnly");
    }

    @Test
    @DisplayName("Login con credenciales inválidas retorna HTTP 401")
    void rechazaLoginCredencialesInvalidas() throws Exception {
        String loginInvalido = """
                {
                    "email": "admin@overtext.pe",
                    "password": "ClaveIncorrecta999"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginInvalido))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Debe consultar los productos sembrados en Supabase mediante JPA y Select Nativo")
    void probarConexionYConsultasSupabase() {
        List<Producto> todos = productoRepository.findAll();
        assertThat(todos).hasSizeGreaterThanOrEqualTo(7);

        List<Producto> activosJpa = productoRepository.findByActivoTrue();
        assertThat(activosJpa).hasSizeGreaterThanOrEqualTo(7);

        List<Producto> disponiblesNativo = productoRepository.listarProductosDisponiblesNativo();
        assertThat(disponiblesNativo).hasSizeGreaterThanOrEqualTo(7);
    }

    @Test
    @DisplayName("GET /api/productos debe retornar HTTP 200 con cookie HttpOnly")
    void probarEndpointRestProductos() throws Exception {
        mockMvc.perform(get("/api/productos")
                        .cookie(cookieAdmin)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").exists())
                .andExpect(jsonPath("$[0].precio").isNumber());
    }

    @Test
    @DisplayName("GET /api/productos/nativos debe retornar HTTP 200 con la consulta SQL nativa")
    void probarEndpointRestNativo() throws Exception {
        mockMvc.perform(get("/api/productos/nativos")
                        .cookie(cookieAdmin)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stock").isNumber());
    }

    @Test
    @DisplayName("GET /api/productos/{id} con ID negativo retorna HTTP 400 por validación @Positive")
    void probarEndpointRestProductoIdInvalido() throws Exception {
        mockMvc.perform(get("/api/productos/-5")
                        .cookie(cookieAdmin)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores").exists());
    }

    @Test
    @DisplayName("GET /api/productos/buscar valida @RequestParam (@NotBlank y @Size)")
    void probarEndpointBuscarPorNombreValidado() throws Exception {
        mockMvc.perform(get("/api/productos/buscar")
                        .param("nombre", "Short")
                        .cookie(cookieAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").exists());

        mockMvc.perform(get("/api/productos/buscar")
                        .param("nombre", "A")
                        .cookie(cookieAdmin))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("GET /api/productos/{id} inexistente debe retornar HTTP 404")
    void probarEndpointRestProductoNoEncontrado() throws Exception {
        mockMvc.perform(get("/api/productos/999999")
                        .cookie(cookieAdmin)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/productos con campos inválidos retorna HTTP 400 por Bean Validation")
    void probarEndpointRestProductoPostInvalido() throws Exception {
        String jsonInvalido = """
                {
                    "codigo": "",
                    "nombre": "A",
                    "precio": -10.0,
                    "stock": -1,
                    "colorNombre": "",
                    "colorHex": "",
                    "correoProveedor": "invalido",
                    "categoriaId": -1
                }
                """;

        mockMvc.perform(post("/api/productos")
                        .cookie(cookieAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.codigo").exists())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.precio").exists())
                .andExpect(jsonPath("$.errores.correoProveedor").exists());
    }

    @Test
    @DisplayName("Ciclo completo CRUD de Producto: POST (201), PUT (200) y DELETE (204)")
    void probarCicloCompletoCrudProducto() throws Exception {
        String codigoTemporal = "PROD-TEST-" + System.currentTimeMillis();
        String jsonCrear = String.format("""
                {
                    "codigo": "%s",
                    "nombre": "Short Temporal Para Test",
                    "slogan": "Short de prueba automatizada",
                    "descripcion": "Verificación de ciclo CRUD en Supabase",
                    "precio": 49.90,
                    "precioPack": 39.90,
                    "stock": 15,
                    "imagenPrincipal": "/assets/img/test.webp",
                    "colorNombre": "Gris Carbón",
                    "colorHex": "#222222",
                    "correoProveedor": "test@overtext.pe",
                    "categoriaId": 1
                }
                """, codigoTemporal);

        MvcResult resultadoPost = mockMvc.perform(post("/api/productos")
                        .cookie(cookieAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCrear))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.codigo").value(codigoTemporal))
                .andReturn();

        Number idNum = JsonPath.read(resultadoPost.getResponse().getContentAsString(), "$.id");
        long productoId = idNum.longValue();

        String jsonActualizar = String.format("""
                {
                    "codigo": "%s",
                    "nombre": "Short Temporal Actualizado",
                    "slogan": "Actualizado para test",
                    "descripcion": "Descripción actualizada",
                    "precio": 55.00,
                    "precioPack": 42.00,
                    "stock": 25,
                    "imagenPrincipal": "/assets/img/test-upd.webp",
                    "colorNombre": "Gris Carbón",
                    "colorHex": "#222222",
                    "correoProveedor": "test.actualizado@overtext.pe",
                    "categoriaId": 1
                }
                """, codigoTemporal);

        mockMvc.perform(put("/api/productos/" + productoId)
                        .cookie(cookieAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonActualizar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Short Temporal Actualizado"))
                .andExpect(jsonPath("$.precio").value(55.00));

        mockMvc.perform(delete("/api/productos/" + productoId)
                        .cookie(cookieAdmin))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/productos/" + productoId)
                        .cookie(cookieAdmin))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/roles debe retornar HTTP 200 con el catálogo de roles")
    void probarEndpointRestRoles() throws Exception {
        mockMvc.perform(get("/api/roles")
                        .cookie(cookieAdmin)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").exists());
    }

    @Test
    @DisplayName("GET /api/usuarios debe retornar HTTP 200 con la lista de usuarios activos")
    void probarEndpointRestUsuarios() throws Exception {
        mockMvc.perform(get("/api/usuarios")
                        .cookie(cookieAdmin)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").exists());
    }

    @Test
    @DisplayName("Ciclo de Usuario: POST (201), PUT (200), login con BCrypt, duplicado (400) y DELETE baja lógica (204)")
    void probarCicloUsuario() throws Exception {
        String emailTemporal = "usuario.test." + System.currentTimeMillis() + "@overtext.pe";
        String jsonUsuario = String.format("""
                {
                    "email": "%s",
                    "password": "PasswordSeguro123",
                    "nombre": "Usuario Prueba Test",
                    "rolId": 2
                }
                """, emailTemporal);

        MvcResult resultadoPost = mockMvc.perform(post("/api/usuarios")
                        .cookie(cookieAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonUsuario))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value(emailTemporal))
                .andExpect(jsonPath("$.rolNombre").value("CLIENTE"))
                .andReturn();

        Number idNum = JsonPath.read(resultadoPost.getResponse().getContentAsString(), "$.id");
        long usuarioId = idNum.longValue();

        String loginNuevoUsuario = String.format("""
                {
                    "email": "%s",
                    "password": "PasswordSeguro123"
                }
                """, emailTemporal);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginNuevoUsuario))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.SET_COOKIE));

        String jsonActualizarUsuario = String.format("""
                {
                    "email": "%s",
                    "password": "PasswordActualizado456",
                    "nombre": "Usuario Prueba Actualizado",
                    "rolId": 2
                }
                """, emailTemporal);

        mockMvc.perform(put("/api/usuarios/" + usuarioId)
                        .cookie(cookieAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonActualizarUsuario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Usuario Prueba Actualizado"));

        mockMvc.perform(post("/api/usuarios")
                        .cookie(cookieAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonUsuario))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/usuarios/" + usuarioId)
                        .cookie(cookieAdmin))
                .andExpect(status().isNoContent());
    }
}
