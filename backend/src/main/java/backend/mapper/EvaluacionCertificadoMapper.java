package backend.mapper;

import backend.model.CertificadoExperiencia;
import backend.model.EvaluacionDesempeno;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EvaluacionCertificadoMapper {

    // R12.4: Registrar evaluación
    @Insert("INSERT INTO evaluaciones_desempeno (id_tarea, id_oferente, id_consultor, calificacion, observaciones) " +
            "VALUES (#{idTarea}, #{idOferente}, #{idConsultor}, #{calificacion}, #{observaciones})")
    @Options(useGeneratedKeys = true, keyProperty = "idEvaluacion")
    int insertarEvaluacion(EvaluacionDesempeno evaluacion);

    @Select("SELECT COUNT(*) FROM evaluaciones_desempeno WHERE id_tarea = #{idTarea}")
    int contarEvaluacionPorTarea(@Param("idTarea") Integer idTarea);

    // R13.1: Historial de evaluaciones del consultor con detalles de la tarea y oferente
    @Select("SELECT e.*, " +
            "       t.titulo AS titulo_tarea, " +
            "       t.duracion_horas, " +
            "       t.conocimientos_adjudicados, " +
            "       o.razon_social AS nombre_oferente " +
            "FROM evaluaciones_desempeno e " +
            "INNER JOIN tareas_contratos t ON e.id_tarea = t.id_tarea " +
            "INNER JOIN oferentes o ON e.id_oferente = o.id_oferente " +
            "WHERE e.id_consultor = #{idConsultor} " +
            "ORDER BY e.fecha_evaluacion DESC")
    List<EvaluacionDesempeno> listarHistorialPorConsultor(@Param("idConsultor") Integer idConsultor);

    // R15: Certificados emitidos
    @Insert("INSERT INTO certificados_experiencia (id_consultor, calificacion_ponderada, aval_institucional, codigo_verificacion) " +
            "VALUES (#{idConsultor}, #{calificacionPonderada}, #{avalInstitucional}, #{codigoVerificacion})")
    @Options(useGeneratedKeys = true, keyProperty = "idCertificado")
    int insertarCertificado(CertificadoExperiencia certificado);

    @Select("SELECT * FROM certificados_experiencia WHERE id_consultor = #{idConsultor} ORDER BY fecha_emision DESC")
    List<CertificadoExperiencia> listarCertificadosPorConsultor(@Param("idConsultor") Integer idConsultor);

    @Select("SELECT * FROM certificados_experiencia WHERE codigo_verificacion = #{codigo}")
    CertificadoExperiencia buscarPorCodigo(@Param("codigo") String codigo);
}
