package backend.model;

import lombok.Data;

@Data
public class Oferente {
    private Integer idOferente;
    private Integer idUsuario;
    private String tipoOferente; // PERSONA_NATURAL, PERSONA_JURIDICA
    private String razonSocial;
    private String contacto;
    private Boolean verificado;
}
