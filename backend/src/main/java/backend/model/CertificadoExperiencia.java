package backend.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CertificadoExperiencia {
    private Integer idCertificado;
    private Integer idConsultor;
    private LocalDateTime fechaEmision;
    private Double calificacionPonderada;
    private String avalInstitucional;
    private String codigoVerificacion;
}
