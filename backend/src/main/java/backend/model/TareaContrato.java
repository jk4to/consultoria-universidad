package backend.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TareaContrato {
    private Integer idTarea;
    private Integer idOferente;
    private Integer idConsultorAdjudicado;
    private String titulo;
    private String descripcion;
    private String entregables;
    private String conocimientosReq;
    private String conocimientosAdjudicados; // Snapshot R5.3
    private Integer duracionHoras; // 1 hasta 8760 (1 año)
    private String estado; // ABIERTA, EN_REVISION, ADJUDICADA, EN_EJECUCION, FINALIZADA, CANCELADA
    private LocalDateTime fechaPublicacion;
    private LocalDateTime fechaAdjudicacion;

    // Campo auxiliar para mostrar el nombre/razón social del oferente en listados
    private String nombreOferente;
}
