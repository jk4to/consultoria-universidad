package backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ActualizarOferenteRequest {
    @NotBlank(message = "El tipo de oferente es obligatorio")
    private String tipoOferente; // PERSONA_NATURAL o PERSONA_JURIDICA

    @NotBlank(message = "El nombre o razón social es obligatorio")
    private String razonSocial;

    @NotBlank(message = "El dato de contacto es obligatorio")
    private String contacto;
}
