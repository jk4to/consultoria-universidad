package backend.service;

import backend.config.JwtUtil;
import backend.dto.AuthResponse;
import backend.dto.LoginRequest;
import backend.dto.RegistroRequest;
import backend.mapper.UsuarioMapper;
import backend.model.ConsultorCasual;
import backend.model.Oferente;
import backend.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        if (usuarioMapper.buscarPorCorreo(req.getCorreo()) != null) {
            throw new RuntimeException("El correo ya está registrado en el sistema.");
        }

        if (!req.getRol().equals("OFERENTE") && !req.getRol().equals("CONSULTOR_CASUAL")) {
            throw new RuntimeException("Rol no permitido para registro público.");
        }

        Usuario usuario = new Usuario();
        usuario.setCorreo(req.getCorreo());
        usuario.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        usuario.setRol(req.getRol());
        usuario.setEstado("ACTIVO");
        usuarioMapper.insertarUsuario(usuario);

        if (req.getRol().equals("OFERENTE")) {
            Oferente oferente = new Oferente();
            oferente.setIdUsuario(usuario.getIdUsuario());
            oferente.setTipoOferente(req.getTipoOferente() != null ? req.getTipoOferente() : "PERSONA_NATURAL");
            oferente.setRazonSocial(req.getRazonSocial());
            oferente.setContacto(req.getContacto());
            oferente.setVerificado(false);
            usuarioMapper.insertarOferente(oferente);
        } else {
            if (req.getNombres() == null || req.getNombres().isBlank() ||
                    req.getApellidoPaterno() == null || req.getApellidoPaterno().isBlank()) {
                throw new RuntimeException("Los nombres y el apellido paterno son obligatorios para el consultor casual.");
            }

            ConsultorCasual consultor = new ConsultorCasual();
            consultor.setIdUsuario(usuario.getIdUsuario());
            consultor.setNombres(req.getNombres().trim());
            consultor.setApellidoPaterno(req.getApellidoPaterno().trim());
            consultor.setApellidoMaterno(
                    (req.getApellidoMaterno() != null && !req.getApellidoMaterno().isBlank())
                            ? req.getApellidoMaterno().trim() : null
            );
            consultor.setCarrera(req.getCarrera());
            consultor.setAvanceAcademico(req.getAvanceAcademico());
            consultor.setHabilidades(req.getHabilidades());
            consultor.setPromedioPonderado(0.0);
            usuarioMapper.insertarConsultor(consultor);

        }

        String token = jwtUtil.generarToken(usuario.getCorreo(), usuario.getRol(), usuario.getIdUsuario());
        return new AuthResponse(token, usuario.getIdUsuario(), usuario.getCorreo(), usuario.getRol(), "Registro exitoso");
    }

    public AuthResponse login(LoginRequest req) {
        Usuario usuario = usuarioMapper.buscarPorCorreo(req.getCorreo());
        if (usuario == null || !passwordEncoder.matches(req.getPassword(), usuario.getPasswordHash())) {
            throw new RuntimeException("Credenciales incorrectas.");
        }

        if (!"ACTIVO".equals(usuario.getEstado())) {
            throw new RuntimeException("La cuenta se encuentra " + usuario.getEstado());
        }

        String token = jwtUtil.generarToken(usuario.getCorreo(), usuario.getRol(), usuario.getIdUsuario());
        return new AuthResponse(token, usuario.getIdUsuario(), usuario.getCorreo(), usuario.getRol(), "Inicio de sesión exitoso");
    }
}
