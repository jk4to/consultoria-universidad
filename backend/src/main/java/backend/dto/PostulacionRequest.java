package backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostulacionRequest {
    private String mensaje; // Carta de presentación o nota breve (opcional)

    @NotNull(message = "Debe confirmar su disponibilidad para ejecutar la tarea")
    private Boolean disponibilidad;
}
