package backend.mapper;

import backend.model.ConsultorCasual;
import backend.model.Oferente;
import org.apache.ibatis.annotations.*;

@Mapper
public interface PerfilMapper {

    // --- OFERENTE (R4) ---
    @Select("SELECT * FROM oferentes WHERE id_usuario = #{idUsuario}")
    Oferente obtenerOferentePorIdUsuario(@Param("idUsuario") Integer idUsuario);

    @Select("SELECT * FROM oferentes WHERE id_oferente = #{idOferente}")
    Oferente obtenerOferentePorId(@Param("idOferente") Integer idOferente);

    @Update("UPDATE oferentes SET tipo_oferente = #{tipoOferente}, razon_social = #{razonSocial}, contacto = #{contacto} " +
            "WHERE id_usuario = #{idUsuario}")
    int actualizarOferente(Oferente oferente);

    // --- CONSULTOR CASUAL (R5) ---
    @Select("SELECT * FROM consultores_casuales WHERE id_usuario = #{idUsuario}")
    ConsultorCasual obtenerConsultorPorIdUsuario(@Param("idUsuario") Integer idUsuario);

    @Select("SELECT * FROM consultores_casuales WHERE id_consultor = #{idConsultor}")
    ConsultorCasual obtenerConsultorPorId(@Param("idConsultor") Integer idConsultor);

    @Update("UPDATE consultores_casuales SET nombres = #{nombres}, apellido_paterno = #{apellidoPaterno}, " +
            "apellido_materno = #{apellidoMaterno}, carrera = #{carrera}, avance_academico = #{avanceAcademico}, " +
            "habilidades = #{habilidades} WHERE id_usuario = #{idUsuario}")
    int actualizarConsultor(ConsultorCasual consultor);

    @Update("UPDATE consultores_casuales SET promedio_ponderado = #{promedioPonderado} WHERE id_consultor = #{idConsultor}")
    int actualizarPromedioPonderado(@Param("idConsultor") Integer idConsultor,
                                    @Param("promedioPonderado") Double promedioPonderado);

}
