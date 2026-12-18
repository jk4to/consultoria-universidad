package backend.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Usuario {
    private Integer idUsuario;
    private String correo;
    private String passwordHash;
    private String rol; // CONSULTOR_CASUAL, OFERENTE, ADMINISTRADOR
    private String estado; // ACTIVO, SUSPENDIDO, INACTIVO
    private LocalDateTime fechaRegistro;
}
