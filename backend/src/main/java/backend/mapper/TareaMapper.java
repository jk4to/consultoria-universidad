package backend.mapper;

import backend.model.TareaContrato;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TareaMapper {

    // R6.4: Publicar tarea
    @Insert("INSERT INTO tareas_contratos (id_oferente, titulo, descripcion, entregables, conocimientos_req, duracion_horas, estado) " +
            "VALUES (#{idOferente}, #{titulo}, #{descripcion}, #{entregables}, #{conocimientosReq}, #{duracionHoras}, #{estado})")
    @Options(useGeneratedKeys = true, keyProperty = "idTarea")
    int insertarTarea(TareaContrato tarea);

    // Consultar por ID (con nombre del oferente)
    @Select("SELECT t.*, o.razon_social AS nombre_oferente " +
            "FROM tareas_contratos t " +
            "INNER JOIN oferentes o ON t.id_oferente = o.id_oferente " +
            "WHERE t.id_tarea = #{idTarea}")
    TareaContrato buscarPorId(@Param("idTarea") Integer idTarea);

    // Listar tareas de un oferente específico
    @Select("SELECT t.*, o.razon_social AS nombre_oferente " +
            "FROM tareas_contratos t " +
            "INNER JOIN oferentes o ON t.id_oferente = o.id_oferente " +
            "WHERE t.id_oferente = #{idOferente} " +
            "ORDER BY t.fecha_publicacion DESC")
    List<TareaContrato> listarPorOferente(@Param("idOferente") Integer idOferente);

    // R8.1 y R8.2: Buscar y filtrar tareas disponibles (ABIERTA)
    @Select("<script>" +
            "SELECT t.*, o.razon_social AS nombre_oferente " +
            "FROM tareas_contratos t " +
            "INNER JOIN oferentes o ON t.id_oferente = o.id_oferente " +
            "WHERE t.estado = 'ABIERTA' " +
            "<if test='busqueda != null and busqueda != \"\"'>" +
            "  AND (LOWER(t.titulo) LIKE LOWER(CONCAT('%', #{busqueda}, '%')) " +
            "       OR LOWER(t.descripcion) LIKE LOWER(CONCAT('%', #{busqueda}, '%')) " +
            "       OR LOWER(t.conocimientos_req) LIKE LOWER(CONCAT('%', #{busqueda}, '%'))) " +
            "</if>" +
            "<if test='minHoras != null'>" +
            "  AND t.duracion_horas &gt;= #{minHoras} " +
            "</if>" +
            "<if test='maxHoras != null'>" +
            "  AND t.duracion_horas &lt;= #{maxHoras} " +
            "</if>" +
            "ORDER BY t.fecha_publicacion DESC" +
            "</script>")
    List<TareaContrato> buscarDisponibles(@Param("busqueda") String busqueda,
                                          @Param("minHoras") Integer minHoras,
                                          @Param("maxHoras") Integer maxHoras);

    // R7.1: Editar convocatoria (solo si sigue ABIERTA)
    @Update("UPDATE tareas_contratos SET titulo = #{titulo}, descripcion = #{descripcion}, " +
            "entregables = #{entregables}, conocimientos_req = #{conocimientosReq}, duracion_horas = #{duracionHoras} " +
            "WHERE id_tarea = #{idTarea}")
    int actualizarTarea(TareaContrato tarea);

    // R7.2: Cambiar estado (ej. CANCELADA)
    @Update("UPDATE tareas_contratos SET estado = #{estado} WHERE id_tarea = #{idTarea}")
    int cambiarEstado(@Param("idTarea") Integer idTarea, @Param("estado") String estado);

    // R10.3 y R5.3: Adjudicar tarea guardando el snapshot de conocimientos del consultor
    @Update("UPDATE tareas_contratos " +
            "SET id_consultor_adjudicado = #{idConsultor}, " +
            "    conocimientos_adjudicados = #{conocimientosAdjudicados}, " +
            "    estado = 'ADJUDICADA', " +
            "    fecha_adjudicacion = CURRENT_TIMESTAMP " +
            "WHERE id_tarea = #{idTarea}")
    int adjudicarTarea(@Param("idTarea") Integer idTarea,
                       @Param("idConsultor") Integer idConsultor,
                       @Param("conocimientosAdjudicados") String conocimientosAdjudicados);

    // R11.1: Listar tareas adjudicadas a un consultor casual
    @Select("SELECT t.*, o.razon_social AS nombre_oferente " +
            "FROM tareas_contratos t " +
            "INNER JOIN oferentes o ON t.id_oferente = o.id_oferente " +
            "WHERE t.id_consultor_adjudicado = #{idConsultor} " +
            "ORDER BY t.fecha_adjudicacion DESC")
    List<TareaContrato> listarAdjudicadasPorConsultor(@Param("idConsultor") Integer idConsultor);
}
