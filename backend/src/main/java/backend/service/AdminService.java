package backend.service;

import backend.dto.ReporteIncidenciaRequest;
import backend.dto.ResolverIncidenciaRequest;
import backend.mapper.AdminMapper;
import backend.mapper.UsuarioMapper;
import backend.model.Administrador;
import backend.model.IncidenciaEvento;
import backend.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminMapper adminMapper;
    private final UsuarioMapper usuarioMapper;

    private Administrador obtenerAdminAutenticado(String correo) {
        Usuario usuario = usuarioMapper.buscarPorCorreo(correo);
        if (usuario == null) throw new RuntimeException("Usuario no encontrado.");
        Administrador admin = adminMapper.obtenerAdminPorIdUsuario(usuario.getIdUsuario());
        if (admin == null) throw new RuntimeException("Perfil de administrador no encontrado.");
        return admin;
    }

    // Método auxiliar para registrar eventos de auditoría (R19.1)
    public void registrarAuditoria(Integer idUsuario, Integer idAdmin, String detalle) {
        IncidenciaEvento log = new IncidenciaEvento();
        log.setIdUsuario(idUsuario);
        log.setIdAdmin(idAdmin);
        log.setTipoEvento("AUDITORIA");
        log.setDescripcion(detalle);
        log.setEstado("CERRADA");
        log.setResolucion("Registro automático del sistema");
        adminMapper.insertarEvento(log);
    }

    // --- R16: GESTIÓN DE CUENTAS Y VALIDACIONES ---
    public List<Usuario> listarUsuarios(String rol, String estado, String busqueda) {
        return adminMapper.listarUsuarios(rol, estado, busqueda);
    }

    @Transactional
    public void cambiarEstadoCuenta(String correoAdmin, Integer idUsuarioObjetivo, String nuevoEstado) {
        if (!nuevoEstado.equals("ACTIVO") && !nuevoEstado.equals("SUSPENDIDO") && !nuevoEstado.equals("INACTIVO")) {
            throw new RuntimeException("Estado inválido. Use ACTIVO, SUSPENDIDO o INACTIVO.");
        }
        Administrador admin = obtenerAdminAutenticado(correoAdmin);
        int filas = adminMapper.cambiarEstadoUsuario(idUsuarioObjetivo, nuevoEstado);
        if (filas == 0) throw new RuntimeException("Usuario objetivo no encontrado.");

        registrarAuditoria(idUsuarioObjetivo, admin.getIdAdmin(),
                "Cambio de estado de cuenta ID " + idUsuarioObjetivo + " a " + nuevoEstado);
    }

    @Transactional
    public void validarOferente(String correoAdmin, Integer idOferente, Boolean verificado) {
        Administrador admin = obtenerAdminAutenticado(correoAdmin);
        int filas = adminMapper.verificarOferente(idOferente, verificado);
        if (filas == 0) throw new RuntimeException("Oferente no encontrado.");

        registrarAuditoria(null, admin.getIdAdmin(),
                "Oferente ID " + idOferente + " marcado como verificado=" + verificado);
    }

    // --- R17: MODERACIÓN DE PUBLICACIONES ---
    @Transactional
    public void darDeBajaPublicacion(String correoAdmin, Integer idTarea, String motivo) {
        Administrador admin = obtenerAdminAutenticado(correoAdmin);
        int filas = adminMapper.darDeBajaTarea(idTarea);
        if (filas == 0) throw new RuntimeException("Tarea o publicación no encontrada.");

        registrarAuditoria(null, admin.getIdAdmin(),
                "Moderación: Publicación ID " + idTarea + " dada de baja. Motivo: " + motivo);
    }

    // --- R18: REPORTAR Y RESOLVER INCIDENCIAS / QUEJAS ---
    public IncidenciaEvento crearReporte(String correoUsuario, ReporteIncidenciaRequest req) {
        if (!req.getTipoEvento().equals("INCIDENCIA") && !req.getTipoEvento().equals("MODERACION")) {
            throw new RuntimeException("Tipo de reporte inválido. Use INCIDENCIA o MODERACION.");
        }
        Usuario usuario = usuarioMapper.buscarPorCorreo(correoUsuario);
        if (usuario == null) throw new RuntimeException("Usuario no encontrado.");

        IncidenciaEvento evento = new IncidenciaEvento();
        evento.setIdUsuario(usuario.getIdUsuario());
        evento.setTipoEvento(req.getTipoEvento());
        evento.setDescripcion(req.getDescripcion().trim());
        evento.setEstado("ABIERTA");

        adminMapper.insertarEvento(evento);
        return evento;
    }

    public List<IncidenciaEvento> listarEventosYLogs(String tipoEvento, String estado) {
        return adminMapper.listarEventos(tipoEvento, estado);
    }

    public void resolverIncidencia(String correoAdmin, Integer idRegistro, ResolverIncidenciaRequest req) {
        if (!req.getEstado().equals("EN_PROCESO") && !req.getEstado().equals("RESUELTA") && !req.getEstado().equals("CERRADA")) {
            throw new RuntimeException("Estado inválido. Use EN_PROCESO, RESUELTA o CERRADA.");
        }
        Administrador admin = obtenerAdminAutenticado(correoAdmin);
        int filas = adminMapper.resolverEvento(idRegistro, admin.getIdAdmin(), req.getEstado(), req.getResolucion().trim());
        if (filas == 0) throw new RuntimeException("Registro de incidencia no encontrado.");
    }

    // --- R19.2: DASHBOARD DE INDICADORES ---
    public Map<String, Object> obtenerIndicadores() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsuarios", adminMapper.contarUsuarios());
        stats.put("totalTareas", adminMapper.contarTareas());
        stats.put("totalCertificadosEmitidos", adminMapper.contarCertificados());
        stats.put("incidenciasPendientes", adminMapper.contarIncidenciasPendientes());
        return stats;
    }
}
