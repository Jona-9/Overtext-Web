package pe.edu.utp.overtext.service;

import pe.edu.utp.overtext.dto.AuthResponse;
import pe.edu.utp.overtext.dto.LoginRequest;
import pe.edu.utp.overtext.dto.RegisterRequest;
import pe.edu.utp.overtext.dto.UsuarioResponseDTO;

public interface AuthService {

    UsuarioResponseDTO registrar(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
