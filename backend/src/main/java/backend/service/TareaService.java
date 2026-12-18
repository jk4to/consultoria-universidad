package backend.service;

import backend.dto.TareaRequest;
import backend.mapper.PerfilMapper;
import backend.mapper.TareaMapper;
import backend.mapper.UsuarioMapper;
import backend.model.Oferente;
import backend.model.TareaContrato;
import backend.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TareaService {

    private final TareaMapper tareaMapper;
    private final PerfilMapper perfilMapper;
    private final UsuarioMapper usuarioMapper;

    private Oferente obtenerOferenteAutenticado(String correo) {
        Usuario usuario = usuarioMapper.buscarPorCorreo(correo);
        if (usuario == null) throw new RuntimeException("Usuario no encontrado.");
        Oferente oferente = perfilMapper.obtenerOferentePorIdUsuario(usuario.getIdUsuario());
        if (oferente == null) throw new RuntimeException("Perfil de oferente no encontrado.");
        return oferente;
    }

    // R6: Publicar nueva tarea o contrato
    public TareaContrato publicarTarea(String correo, TareaRequest req) {
        Oferente oferente = obtenerOferenteAutenticado(correo);

        TareaContrato tarea = new TareaContrato();
        tarea.setIdOferente(oferente.getIdOferente());
        tarea.setTitulo(req.getTitulo().trim());
        tarea.setDescripcion(req.getDescripcion().trim());
        tarea.setEntregables(req.getEntregables().trim());
        tarea.setConocimientosReq(req.getConocimientosReq().trim());
        tarea.setDuracionHoras(req.getDuracionHoras());
        tarea.setEstado("ABIERTA");

        tareaMapper.insertarTarea(tarea);
        return tareaMapper.buscarPorId(tarea.getIdTarea());
    }

    // Listar publicaciones del oferente logueado
    public List<TareaContrato> misPublicaciones(String correo) {
        Oferente oferente = obtenerOferenteAutenticado(correo);
        return tareaMapper.listarPorOferente(oferente.getIdOferente());
    }

    // R7.1: Editar convocatoria no adjudicada
    public TareaContrato editarTarea(String correo, Integer idTarea, TareaRequest req) {
        Oferente oferente = obtenerOferenteAutenticado(correo);
        TareaContrato tarea = tareaMapper.buscarPorId(idTarea);

        if (tarea == null) throw new RuntimeException("Tarea o contrato no encontrado.");
        if (!tarea.getIdOferente().equals(oferente.getIdOferente())) {
            throw new RuntimeException("No tienes permiso para editar esta publicación.");
        }
        if (!"ABIERTA".equals(tarea.getEstado())) {
            throw new RuntimeException("Solo se pueden editar convocatorias en estado ABIERTA (estado actual: " + tarea.getEstado() + ").");
        }

        tarea.setTitulo(req.getTitulo().trim());
        tarea.setDescripcion(req.getDescripcion().trim());
        tarea.setEntregables(req.getEntregables().trim());
        tarea.setConocimientosReq(req.getConocimientosReq().trim());
        tarea.setDuracionHoras(req.getDuracionHoras());

        tareaMapper.actualizarTarea(tarea);
        return tareaMapper.buscarPorId(idTarea);
    }

    // R7.2: Cerrar / cancelar convocatoria
    public void cerrarConvocatoria(String correo, Integer idTarea) {
        Oferente oferente = obtenerOferenteAutenticado(correo);
        TareaContrato tarea = tareaMapper.buscarPorId(idTarea);

        if (tarea == null) throw new RuntimeException("Tarea o contrato no encontrado.");
        if (!tarea.getIdOferente().equals(oferente.getIdOferente())) {
            throw new RuntimeException("No tienes permiso para cerrar esta publicación.");
        }
        if (!"ABIERTA".equals(tarea.getEstado()) && !"EN_REVISION".equals(tarea.getEstado())) {
            throw new RuntimeException("No se puede cancelar una tarea ya adjudicada o finalizada.");
        }

        tareaMapper.cambiarEstado(idTarea, "CANCELADA");
    }

    // R8: Catálogo público y filtros de búsqueda
    public List<TareaContrato> buscarTareasDisponibles(String busqueda, Integer minHoras, Integer maxHoras) {
        return tareaMapper.buscarDisponibles(busqueda, minHoras, maxHoras);
    }

    public TareaContrato obtenerDetallePublico(Integer idTarea) {
        TareaContrato tarea = tareaMapper.buscarPorId(idTarea);
        if (tarea == null) throw new RuntimeException("La tarea solicitada no existe.");
        return tarea;
    }
}
