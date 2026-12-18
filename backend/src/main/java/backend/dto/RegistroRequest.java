package backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegistroRequest {
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválido")
    private String correo;

    @NotBlank(message = "La contraseña es requerida")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    private String password;

    @NotBlank(message = "El rol es obligatorio")
    private String rol; // OFERENTE o CONSULTOR_CASUAL

    // Campos si es OFERENTE
    private String tipoOferente; // PERSONA_NATURAL o PERSONA_JURIDICA
    private String razonSocial;
    private String contacto;

    // Campos si es CONSULTOR_CASUAL
    // Campos si es CONSULTOR_CASUAL
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno; // Opcional
    private String carrera;
    private String avanceAcademico;
    private String habilidades;

}
