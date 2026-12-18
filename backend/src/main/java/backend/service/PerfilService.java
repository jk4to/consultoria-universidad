package backend.service;

import backend.dto.ActualizarConsultorRequest;
import backend.dto.ActualizarOferenteRequest;
import backend.mapper.PerfilMapper;
import backend.mapper.UsuarioMapper;
import backend.model.ConsultorCasual;
import backend.model.Oferente;
import backend.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PerfilService {

    private final PerfilMapper perfilMapper;
    private final UsuarioMapper usuarioMapper;

    private Usuario obtenerUsuarioAutenticado(String correo) {
        Usuario usuario = usuarioMapper.buscarPorCorreo(correo);
        if (usuario == null) {
            throw new RuntimeException("Usuario no encontrado.");
        }
        return usuario;
    }

    // --- LÓGICA OFERENTE (R4) ---
    public Oferente miPerfilOferente(String correo) {
        Usuario usuario = obtenerUsuarioAutenticado(correo);
        Oferente oferente = perfilMapper.obtenerOferentePorIdUsuario(usuario.getIdUsuario());
        if (oferente == null) {
            throw new RuntimeException("No existe un perfil de oferente asociado a esta cuenta.");
        }
        return oferente;
    }

    public Oferente actualizarPerfilOferente(String correo, ActualizarOferenteRequest req) {
        if (!req.getTipoOferente().equals("PERSONA_NATURAL") && !req.getTipoOferente().equals("PERSONA_JURIDICA")) {
            throw new RuntimeException("Tipo de oferente inválido. Use PERSONA_NATURAL o PERSONA_JURIDICA.");
        }

        Usuario usuario = obtenerUsuarioAutenticado(correo);
        Oferente oferente = perfilMapper.obtenerOferentePorIdUsuario(usuario.getIdUsuario());
        if (oferente == null) {
            throw new RuntimeException("Perfil de oferente no encontrado.");
        }

        oferente.setTipoOferente(req.getTipoOferente());
        oferente.setRazonSocial(req.getRazonSocial().trim());
        oferente.setContacto(req.getContacto().trim());

        perfilMapper.actualizarOferente(oferente);
        return oferente;
    }

    // --- LÓGICA CONSULTOR CASUAL (R5) ---
    public ConsultorCasual miPerfilConsultor(String correo) {
        Usuario usuario = obtenerUsuarioAutenticado(correo);
        ConsultorCasual consultor = perfilMapper.obtenerConsultorPorIdUsuario(usuario.getIdUsuario());
        if (consultor == null) {
            throw new RuntimeException("No existe un perfil de consultor casual asociado a esta cuenta.");
        }
        return consultor;
    }

    public ConsultorCasual actualizarPerfilConsultor(String correo, ActualizarConsultorRequest req) {
        Usuario usuario = obtenerUsuarioAutenticado(correo);
        ConsultorCasual consultor = perfilMapper.obtenerConsultorPorIdUsuario(usuario.getIdUsuario());
        if (consultor == null) {
            throw new RuntimeException("Perfil de consultor casual no encontrado.");
        }

        consultor.setNombres(req.getNombres().trim());
        consultor.setApellidoPaterno(req.getApellidoPaterno().trim());
        consultor.setApellidoMaterno(
                (req.getApellidoMaterno() != null && !req.getApellidoMaterno().isBlank())
                        ? req.getApellidoMaterno().trim() : null
        );
        consultor.setCarrera(req.getCarrera().trim());
        consultor.setAvanceAcademico(req.getAvanceAcademico().trim());
        consultor.setHabilidades(req.getHabilidades() != null ? req.getHabilidades().trim() : "");

        perfilMapper.actualizarConsultor(consultor);
        return consultor;
    }

    // --- CONSULTA PÚBLICA DE PERFILES (Para revisión de postulantes u oferentes) ---
    public ConsultorCasual verConsultorPorId(Integer idConsultor) {
        ConsultorCasual consultor = perfilMapper.obtenerConsultorPorId(idConsultor);
        if (consultor == null) throw new RuntimeException("Consultor no encontrado.");
        return consultor;
    }

    public Oferente verOferentePorId(Integer idOferente) {
        Oferente oferente = perfilMapper.obtenerOferentePorId(idOferente);
        if (oferente == null) throw new RuntimeException("Oferente no encontrado.");
        return oferente;
    }
}
