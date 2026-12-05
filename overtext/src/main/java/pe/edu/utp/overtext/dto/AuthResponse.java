package pe.edu.utp.overtext.dto;

public record AuthResponse(
        String token,
        String tipo,
        long expiracion,
        String email,
        String nombre,
        String rol
) {
}
