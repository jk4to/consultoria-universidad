package backend.mapper;

import backend.model.Administrador;
import backend.model.IncidenciaEvento;
import backend.model.Usuario;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AdminMapper {

    @Select("SELECT * FROM administradores WHERE id_usuario = #{idUsuario}")
    Administrador obtenerAdminPorIdUsuario(@Param("idUsuario") Integer idUsuario);

    // R16.1: Listar y filtrar cuentas de usuarios
    @Select("<script>" +
            "SELECT id_usuario, correo, rol, estado, fecha_registro FROM usuarios " +
            "WHERE 1=1 " +
            "<if test='rol != null and rol != \"\"'> AND rol = #{rol} </if>" +
            "<if test='estado != null and estado != \"\"'> AND estado = #{estado} </if>" +
            "<if test='busqueda != null and busqueda != \"\"'> AND LOWER(correo) LIKE LOWER(CONCAT('%', #{busqueda}, '%')) </if>" +
            "ORDER BY fecha_registro DESC" +
            "</script>")
    List<Usuario> listarUsuarios(@Param("rol") String rol,
                                 @Param("estado") String estado,
                                 @Param("busqueda") String busqueda);

    // R16.2: Activar, suspender o inactivar cuenta
    @Update("UPDATE usuarios SET estado = #{estado} WHERE id_usuario = #{idUsuario}")
    int cambiarEstadoUsuario(@Param("idUsuario") Integer idUsuario, @Param("estado") String estado);

    // R16.2: Validar/verificar perfil de un oferente
    @Update("UPDATE oferentes SET verificado = #{verificado} WHERE id_oferente = #{idOferente}")
    int verificarOferente(@Param("idOferente") Integer idOferente, @Param("verificado") Boolean verificado);

    // R17.2: Moderar (dar de baja / cancelar) una tarea o publicación
    @Update("UPDATE tareas_contratos SET estado = 'CANCELADA' WHERE id_tarea = #{idTarea}")
    int darDeBajaTarea(@Param("idTarea") Integer idTarea);

    // R18 & R19: Registrar incidencias, moderaciones o eventos de auditoría
    @Insert("INSERT INTO incidencias_eventos (id_usuario, id_admin, tipo_evento, descripcion, estado, resolucion) " +
            "VALUES (#{idUsuario}, #{idAdmin}, #{tipoEvento}, #{descripcion}, #{estado}, #{resolucion})")
    @Options(useGeneratedKeys = true, keyProperty = "idRegistro")
    int insertarEvento(IncidenciaEvento evento);

    // Listar incidencias y logs con filtros
    @Select("<script>" +
            "SELECT ie.*, u.correo AS correo_usuario " +
            "FROM incidencias_eventos ie " +
            "LEFT JOIN usuarios u ON ie.id_usuario = u.id_usuario " +
            "WHERE 1=1 " +
            "<if test='tipoEvento != null and tipoEvento != \"\"'> AND ie.tipo_evento = #{tipoEvento} </if>" +
            "<if test='estado != null and estado != \"\"'> AND ie.estado = #{estado} </if>" +
            "ORDER BY ie.fecha_evento DESC" +
            "</script>")
    List<IncidenciaEvento> listarEventos(@Param("tipoEvento") String tipoEvento,
                                         @Param("estado") String estado);

    // R18.2: Resolver incidencia o reporte
    @Update("UPDATE incidencias_eventos " +
            "SET id_admin = #{idAdmin}, estado = #{estado}, resolucion = #{resolucion} " +
            "WHERE id_registro = #{idRegistro}")
    int resolverEvento(@Param("idRegistro") Integer idRegistro,
                       @Param("idAdmin") Integer idAdmin,
                       @Param("estado") String estado,
                       @Param("resolucion") String resolucion);

    // R19.2: Indicadores básicos del dashboard administrativo
    @Select("SELECT COUNT(*) FROM usuarios")
    int contarUsuarios();

    @Select("SELECT COUNT(*) FROM tareas_contratos")
    int contarTareas();

    @Select("SELECT COUNT(*) FROM certificados_experiencia")
    int contarCertificados();

    @Select("SELECT COUNT(*) FROM incidencias_eventos WHERE estado IN ('ABIERTA', 'EN_PROCESO')")
    int contarIncidenciasPendientes();
}
