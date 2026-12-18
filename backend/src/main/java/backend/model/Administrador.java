package backend.model;

import lombok.Data;

@Data
public class Administrador {
    private Integer idAdmin;
    private Integer idUsuario;
    private String nivelAcceso; // OPERATIVO, SUPER_ADMIN
}
