package backend.mapper;

import backend.model.Administrador;
import backend.model.ConsultorCasual;
import backend.model.Oferente;
import backend.model.Usuario;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UsuarioMapper {

    @Select("SELECT * FROM usuarios WHERE correo = #{correo}")
    Usuario buscarPorCorreo(@Param("correo") String correo);

    @Insert("INSERT INTO usuarios (correo, password_hash, rol, estado) VALUES (#{correo}, #{passwordHash}, #{rol}, #{estado})")
    @Options(useGeneratedKeys = true, keyProperty = "idUsuario")
    int insertarUsuario(Usuario usuario);

    @Insert("INSERT INTO oferentes (id_usuario, tipo_oferente, razon_social, contacto, verificado) VALUES (#{idUsuario}, #{tipoOferente}, #{razonSocial}, #{contacto}, #{verificado})")
    @Options(useGeneratedKeys = true, keyProperty = "idOferente")
    int insertarOferente(Oferente oferente);

    /*@Insert("INSERT INTO consultores_casuales (id_usuario, carrera, avance_academico, habilidades, promedio_ponderado) VALUES (#{idUsuario}, #{carrera}, #{avanceAcademico}, #{habilidades}, #{promedioPonderado})")
    @Options(useGeneratedKeys = true, keyProperty = "idConsultor")
    int insertarConsultor(ConsultorCasual consultor);*/

    @Insert("INSERT INTO consultores_casuales (id_usuario, nombres, apellido_paterno, apellido_materno, carrera, avance_academico, habilidades, promedio_ponderado) " +
            "VALUES (#{idUsuario}, #{nombres}, #{apellidoPaterno}, #{apellidoMaterno}, #{carrera}, #{avanceAcademico}, #{habilidades}, #{promedioPonderado})")
    @Options(useGeneratedKeys = true, keyProperty = "idConsultor")
    int insertarConsultor(ConsultorCasual consultor);


    @Insert("INSERT INTO administradores (id_usuario, nivel_acceso) VALUES (#{idUsuario}, #{nivelAcceso})")
    @Options(useGeneratedKeys = true, keyProperty = "idAdmin")
    int insertarAdministrador(Administrador admin);
}
