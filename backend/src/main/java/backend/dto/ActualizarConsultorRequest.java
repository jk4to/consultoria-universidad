package backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ActualizarConsultorRequest {
    @NotBlank(message = "Los nombres son obligatorios")
    private String nombres;

    @NotBlank(message = "El apellido paterno es obligatorio")
    private String apellidoPaterno;

    private String apellidoMaterno; // Opcional

    @NotBlank(message = "La carrera es obligatoria")
    private String carrera;

    @NotBlank(message = "El avance académico es obligatorio")
    private String avanceAcademico;

    private String habilidades;
}
