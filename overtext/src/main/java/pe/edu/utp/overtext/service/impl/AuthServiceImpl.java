package pe.edu.utp.overtext.service.impl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.utp.overtext.dto.AuthResponse;
import pe.edu.utp.overtext.dto.LoginRequest;
import pe.edu.utp.overtext.dto.RegisterRequest;
import pe.edu.utp.overtext.dto.UsuarioResponseDTO;
import pe.edu.utp.overtext.entity.Rol;
import pe.edu.utp.overtext.entity.Usuario;
import pe.edu.utp.overtext.repository.RolRepository;
import pe.edu.utp.overtext.repository.UsuarioRepository;
import pe.edu.utp.overtext.service.AuthService;
import pe.edu.utp.overtext.service.JwtService;

@Service
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public UsuarioResponseDTO registrar(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("El correo electrónico ya se encuentra registrado: " + request.email());
        }

        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalArgumentException("Rol por defecto CLIENTE no encontrado"));

        Usuario usuario = new Usuario();
        usuario.setEmail(request.email());
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setNombre(request.nombre());
        usuario.setActivo(true);
        usuario.setRol(rolCliente);

        Usuario guardado = usuarioRepository.save(usuario);
        return new UsuarioResponseDTO(
                guardado.getId(),
                guardado.getEmail(),
                guardado.getNombre(),
                guardado.getActivo(),
                guardado.getRol().getNombre());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()));

        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        String token = jwtService.generateToken(usuario.getEmail());
        String rolNombre = usuario.getRol() != null ? usuario.getRol().getNombre() : "CLIENTE";

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpiration(),
                usuario.getEmail(),
                usuario.getNombre(),
                rolNombre);
    }
}
