package backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TareaRequest {
    @NotBlank(message = "El título de la tarea o contrato es obligatorio")
    private String titulo;

    @NotBlank(message = "La descripción detallada es obligatoria")
    private String descripcion;

    @NotBlank(message = "Los entregables esperados son obligatorios")
    private String entregables;

    @NotBlank(message = "Los conocimientos requeridos son obligatorios")
    private String conocimientosReq;

    @NotNull(message = "La duración en horas es obligatoria")
    @Min(value = 1, message = "La duración mínima es de 1 hora")
    @Max(value = 8760, message = "La duración máxima es de 8760 horas (1 año)")
    private Integer duracionHoras;
}
