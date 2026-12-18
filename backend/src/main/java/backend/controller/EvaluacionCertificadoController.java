package backend.controller;

import backend.dto.EvaluacionRequest;
import backend.service.EvaluacionCertificadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/evaluaciones")
@RequiredArgsConstructor
public class EvaluacionCertificadoController {

    private final EvaluacionCertificadoService service;

    // --- R12: OFERENTE CIERRA Y EVALÚA LA TAREA ---
    @PostMapping("/tarea/{idTarea}")
    @PreAuthorize("hasRole('OFERENTE')")
    public ResponseEntity<?> evaluarTarea(Authentication auth,
                                          @PathVariable Integer idTarea,
                                          @Valid @RequestBody EvaluacionRequest req) {
        try {
            return ResponseEntity.ok(service.evaluarTarea(auth.getName(), idTarea, req));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // --- R13: CONSULTOR CONSULTA SU HISTORIAL Y PONDERACIÓN ---
    @GetMapping("/mi-historial")
    @PreAuthorize("hasRole('CONSULTOR_CASUAL')")
    public ResponseEntity<?> miHistorial(Authentication auth) {
        try {
            return ResponseEntity.ok(service.obtenerMiHistorial(auth.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // --- R15: CONSULTOR EMITE Y DESCARGA CERTIFICADO PDF ---
    @GetMapping("/certificado/descargar")
    @PreAuthorize("hasRole('CONSULTOR_CASUAL')")
    public ResponseEntity<?> descargarCertificado(Authentication auth) {
        try {
            byte[] pdfBytes = service.generarCertificadoPdf(auth.getName());
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Certificado_Experiencia_UAJMS.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/certificado/historial")
    @PreAuthorize("hasRole('CONSULTOR_CASUAL')")
    public ResponseEntity<?> historialCertificados(Authentication auth) {
        try {
            return ResponseEntity.ok(service.misCertificadosEmitidos(auth.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
