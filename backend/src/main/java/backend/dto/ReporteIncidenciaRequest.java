package backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReporteIncidenciaRequest {
    @NotBlank(message = "El tipo de reporte es obligatorio (INCIDENCIA o MODERACION)")
    private String tipoEvento; // INCIDENCIA o MODERACION

    @NotBlank(message = "La descripción del problema o reporte es obligatoria")
    private String descripcion;
}
