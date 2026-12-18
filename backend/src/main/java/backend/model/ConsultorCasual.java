package backend.model;

import lombok.Data;

@Data
public class ConsultorCasual {
    private Integer idConsultor;
    private Integer idUsuario;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno; // Opcional
    private String carrera;
    private String avanceAcademico;
    private String habilidades;
    private Double promedioPonderado;
}
