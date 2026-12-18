package backend.mapper;

import backend.model.Postulacion;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PostulacionMapper {

    // R9.2: Verificar si ya existe postulación
    @Select("SELECT COUNT(*) FROM postulaciones WHERE id_tarea = #{idTarea} AND id_consultor = #{idConsultor}")
    int contarPostulacionExistente(@Param("idTarea") Integer idTarea, @Param("idConsultor") Integer idConsultor);

    // R9.3: Registrar postulación
    @Insert("INSERT INTO postulaciones (id_tarea, id_consultor, mensaje, disponibilidad, estado) " +
            "VALUES (#{idTarea}, #{idConsultor}, #{mensaje}, #{disponibilidad}, #{estado})")
    @Options(useGeneratedKeys = true, keyProperty = "idPostulacion")
    int insertarPostulacion(Postulacion postulacion);

    @Select("SELECT * FROM postulaciones WHERE id_postulacion = #{idPostulacion}")
    Postulacion buscarPorId(@Param("idPostulacion") Integer idPostulacion);

    // R10.1: Listar postulantes de una tarea con los datos académicos del estudiante
    @Select("SELECT p.*, " +
            "       c.nombres AS nombres_consultor, " +
            "       c.apellido_paterno AS apellido_paterno_consultor, " +
            "       c.apellido_materno AS apellido_materno_consultor, " +
            "       c.carrera AS carrera_consultor, " +
            "       c.avance_academico AS avance_academico_consultor, " +
            "       c.habilidades AS habilidades_consultor, " +
            "       c.promedio_ponderado AS promedio_ponderado_consultor " +
            "FROM postulaciones p " +
            "INNER JOIN consultores_casuales c ON p.id_consultor = c.id_consultor " +
            "WHERE p.id_tarea = #{idTarea} " +
            "ORDER BY p.fecha_postulacion ASC")
    List<Postulacion> listarPorTarea(@Param("idTarea") Integer idTarea);

    // Listar postulaciones realizadas por un consultor casual
    @Select("SELECT p.*, t.titulo AS titulo_tarea " +
            "FROM postulaciones p " +
            "INNER JOIN tareas_contratos t ON p.id_tarea = t.id_tarea " +
            "WHERE p.id_consultor = #{idConsultor} " +
            "ORDER BY p.fecha_postulacion DESC")
    List<Postulacion> listarPorConsultor(@Param("idConsultor") Integer idConsultor);

    // R10.2: Aceptar al postulante elegido y rechazar automáticamente a los demás
    @Update("UPDATE postulaciones SET estado = 'ACEPTADA' WHERE id_postulacion = #{idPostulacion}")
    int aceptarPostulacion(@Param("idPostulacion") Integer idPostulacion);

    @Update("UPDATE postulaciones SET estado = 'RECHAZADA' " +
            "WHERE id_tarea = #{idTarea} AND id_postulacion != #{idPostulacion} AND estado = 'ENVIADA'")
    int rechazarOtrasPostulaciones(@Param("idTarea") Integer idTarea, @Param("idPostulacion") Integer idPostulacion);

    @Update("UPDATE postulaciones SET estado = 'RETIRADA' WHERE id_postulacion = #{idPostulacion}")
    int retirarPostulacion(@Param("idPostulacion") Integer idPostulacion);
}
