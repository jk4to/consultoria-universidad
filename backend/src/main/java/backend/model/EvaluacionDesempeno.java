package backend.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EvaluacionDesempeno {
    private Integer idEvaluacion;
    private Integer idTarea;
    private Integer idOferente;
    private Integer idConsultor;
    private Integer calificacion; // 1 a 100
    private String observaciones;
    private LocalDateTime fechaEvaluacion;

    // Campos auxiliares para el historial (R13) y el certificado (R15)
    private String tituloTarea;
    private Integer duracionHoras;
    private String conocimientosAdjudicados;
    private String nombreOferente;
}
