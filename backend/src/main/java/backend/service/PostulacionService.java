package backend.service;

import backend.dto.PostulacionRequest;
import backend.mapper.PerfilMapper;
import backend.mapper.PostulacionMapper;
import backend.mapper.TareaMapper;
import backend.mapper.UsuarioMapper;
import backend.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostulacionService {

    private final PostulacionMapper postulacionMapper;
    private final TareaMapper tareaMapper;
    private final PerfilMapper perfilMapper;
    private final UsuarioMapper usuarioMapper;

    private ConsultorCasual obtenerConsultorAutenticado(String correo) {
        Usuario usuario = usuarioMapper.buscarPorCorreo(correo);
        if (usuario == null) throw new RuntimeException("Usuario no encontrado.");
        ConsultorCasual consultor = perfilMapper.obtenerConsultorPorIdUsuario(usuario.getIdUsuario());
        if (consultor == null) throw new RuntimeException("Perfil de consultor casual no encontrado.");
        return consultor;
    }

    private Oferente obtenerOferenteAutenticado(String correo) {
        Usuario usuario = usuarioMapper.buscarPorCorreo(correo);
        if (usuario == null) throw new RuntimeException("Usuario no encontrado.");
        Oferente oferente = perfilMapper.obtenerOferentePorIdUsuario(usuario.getIdUsuario());
        if (oferente == null) throw new RuntimeException("Perfil de oferente no encontrado.");
        return oferente;
    }

    // --- R9: POSTULARSE A UNA TAREA ---
    public Postulacion postularse(String correo, Integer idTarea, PostulacionRequest req) {
        ConsultorCasual consultor = obtenerConsultorAutenticado(correo);
        TareaContrato tarea = tareaMapper.buscarPorId(idTarea);

        if (tarea == null) throw new RuntimeException("La tarea o contrato no existe.");
        if (!"ABIERTA".equals(tarea.getEstado())) {
            throw new RuntimeException("Esta convocatoria ya no acepta postulaciones (estado: " + tarea.getEstado() + ").");
        }
        if (Boolean.FALSE.equals(req.getDisponibilidad())) {
            throw new RuntimeException("Debes contar con disponibilidad para postularte a esta tarea.");
        }
        if (postulacionMapper.contarPostulacionExistente(idTarea, consultor.getIdConsultor()) > 0) {
            throw new RuntimeException("Ya te has postulado anteriormente a esta tarea.");
        }

        Postulacion postulacion = new Postulacion();
        postulacion.setIdTarea(idTarea);
        postulacion.setIdConsultor(consultor.getIdConsultor());
        postulacion.setMensaje(req.getMensaje() != null ? req.getMensaje().trim() : "");
        postulacion.setDisponibilidad(true);
        postulacion.setEstado("ENVIADA");

        postulacionMapper.insertarPostulacion(postulacion);
        return postulacion;
    }

    public List<Postulacion> misPostulaciones(String correo) {
        ConsultorCasual consultor = obtenerConsultorAutenticado(correo);
        return postulacionMapper.listarPorConsultor(consultor.getIdConsultor());
    }

    public void retirarPostulacion(String correo, Integer idPostulacion) {
        ConsultorCasual consultor = obtenerConsultorAutenticado(correo);
        Postulacion postulacion = postulacionMapper.buscarPorId(idPostulacion);

        if (postulacion == null) throw new RuntimeException("Postulación no encontrada.");
        if (!postulacion.getIdConsultor().equals(consultor.getIdConsultor())) {
            throw new RuntimeException("No tienes permiso para retirar esta postulación.");
        }
        if (!"ENVIADA".equals(postulacion.getEstado())) {
            throw new RuntimeException("Solo puedes retirar postulaciones en estado ENVIADA.");
        }

        postulacionMapper.retirarPostulacion(idPostulacion);
    }

    // --- R10: REVISAR POSTULACIONES Y ADJUDICAR ---
    public List<Postulacion> listarPostulantesDeTarea(String correo, Integer idTarea) {
        Oferente oferente = obtenerOferenteAutenticado(correo);
        TareaContrato tarea = tareaMapper.buscarPorId(idTarea);

        if (tarea == null) throw new RuntimeException("Tarea no encontrada.");
        if (!tarea.getIdOferente().equals(oferente.getIdOferente())) {
            throw new RuntimeException("No tienes permiso para ver los postulantes de esta tarea.");
        }

        return postulacionMapper.listarPorTarea(idTarea);
    }

    @Transactional
    public TareaContrato adjudicarTarea(String correo, Integer idTarea, Integer idPostulacion) {
        Oferente oferente = obtenerOferenteAutenticado(correo);
        TareaContrato tarea = tareaMapper.buscarPorId(idTarea);

        if (tarea == null) throw new RuntimeException("Tarea no encontrada.");
        if (!tarea.getIdOferente().equals(oferente.getIdOferente())) {
            throw new RuntimeException("No tienes permiso para adjudicar esta tarea.");
        }
        if (!"ABIERTA".equals(tarea.getEstado()) && !"EN_REVISION".equals(tarea.getEstado())) {
            throw new RuntimeException("La tarea ya fue adjudicada o cerrada.");
        }

        Postulacion postulacion = postulacionMapper.buscarPorId(idPostulacion);
        if (postulacion == null || !postulacion.getIdTarea().equals(idTarea)) {
            throw new RuntimeException("La postulación no corresponde a esta tarea.");
        }
        if (!"ENVIADA".equals(postulacion.getEstado())) {
            throw new RuntimeException("La postulación seleccionada no está vigente.");
        }

        // Obtener el perfil actual del consultor para guardar el snapshot (R5.3)
        ConsultorCasual consultor = perfilMapper.obtenerConsultorPorId(postulacion.getIdConsultor());
        String snapshotConocimientos = String.format("Carrera: %s | Avance: %s | Habilidades: %s",
                consultor.getCarrera(),
                consultor.getAvanceAcademico(),
                consultor.getHabilidades() != null ? consultor.getHabilidades() : "No especificadas");

        // 1. Aceptar postulación ganadora y rechazar las demás
        postulacionMapper.aceptarPostulacion(idPostulacion);
        postulacionMapper.rechazarOtrasPostulaciones(idTarea, idPostulacion);

        // 2. Adjudicar tarea con el snapshot
        tareaMapper.adjudicarTarea(idTarea, consultor.getIdConsultor(), snapshotConocimientos);

        return tareaMapper.buscarPorId(idTarea);
    }

    // --- R11: GESTIONAR EJECUCIÓN Y ENTREGA (CONSULTOR CASUAL) ---
    public List<TareaContrato> misTareasAdjudicadas(String correo) {
        ConsultorCasual consultor = obtenerConsultorAutenticado(correo);
        return tareaMapper.listarAdjudicadasPorConsultor(consultor.getIdConsultor());
    }

    public TareaContrato iniciarEjecucion(String correo, Integer idTarea) {
        ConsultorCasual consultor = obtenerConsultorAutenticado(correo);
        TareaContrato tarea = tareaMapper.buscarPorId(idTarea);

        if (tarea == null) throw new RuntimeException("Tarea no encontrada.");
        if (!consultor.getIdConsultor().equals(tarea.getIdConsultorAdjudicado())) {
            throw new RuntimeException("Esta tarea no está adjudicada a tu cuenta.");
        }
        if (!"ADJUDICADA".equals(tarea.getEstado())) {
            throw new RuntimeException("Solo puedes iniciar ejecución desde el estado ADJUDICADA.");
        }

        tareaMapper.cambiarEstado(idTarea, "EN_EJECUCION");
        return tareaMapper.buscarPorId(idTarea);
    }

    public TareaContrato registrarEntrega(String correo, Integer idTarea) {
        ConsultorCasual consultor = obtenerConsultorAutenticado(correo);
        TareaContrato tarea = tareaMapper.buscarPorId(idTarea);

        if (tarea == null) throw new RuntimeException("Tarea no encontrada.");
        if (!consultor.getIdConsultor().equals(tarea.getIdConsultorAdjudicado())) {
            throw new RuntimeException("Esta tarea no está adjudicada a tu cuenta.");
        }
        if (!"ADJUDICADA".equals(tarea.getEstado()) && !"EN_EJECUCION".equals(tarea.getEstado())) {
            throw new RuntimeException("La tarea no está en curso para registrar entrega.");
        }

        // Pasa a EN_REVISION para habilitar el cierre y evaluación por el oferente (R11.3)
        tareaMapper.cambiarEstado(idTarea, "EN_REVISION");
        return tareaMapper.buscarPorId(idTarea);
    }
}
