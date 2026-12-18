package backend.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Postulacion {
    private Integer idPostulacion;
    private Integer idTarea;
    private Integer idConsultor;
    private String mensaje;
    private Boolean disponibilidad;
    private LocalDateTime fechaPostulacion;
    private String estado; // ENVIADA, ACEPTADA, RECHAZADA, RETIRADA

    // Campos auxiliares para mostrar información enriquecida en las vistas (P2 y P3)
    private String tituloTarea;
    private String nombresConsultor;
    private String apellidoPaternoConsultor;
    private String apellidoMaternoConsultor;
    private String carreraConsultor;
    private String avanceAcademicoConsultor;
    private String habilidadesConsultor;
    private Double promedioPonderadoConsultor;
}
