package backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private Integer idUsuario;
    private String correo;
    private String rol;
    private String mensaje;
}
