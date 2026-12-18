package backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResolverIncidenciaRequest {
    @NotBlank(message = "El estado es obligatorio (EN_PROCESO, RESUELTA, CERRADA)")
    private String estado;

    @NotBlank(message = "Debe ingresar el detalle de la resolución")
    private String resolucion;
}
