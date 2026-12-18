package backend.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class IncidenciaEvento {
    private Integer idRegistro;
    private Integer idUsuario;
    private Integer idAdmin;
    private String tipoEvento; // INCIDENCIA, MODERACION, AUDITORIA
    private String descripcion;
    private String estado; // ABIERTA, EN_PROCESO, RESUELTA, CERRADA
    private String resolucion;
    private LocalDateTime fechaEvento;

    // Campo auxiliar para mostrar el correo del usuario en el panel P5
    private String correoUsuario;
}
