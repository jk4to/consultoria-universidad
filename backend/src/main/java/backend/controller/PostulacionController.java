package backend.controller;

import backend.dto.PostulacionRequest;
import backend.service.PostulacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/postulaciones")
@RequiredArgsConstructor
public class PostulacionController {

    private final PostulacionService postulacionService;

    // --- RUTAS DEL CONSULTOR CASUAL (R9 y R11) ---
    @PostMapping("/tarea/{idTarea}")
    @PreAuthorize("hasRole('CONSULTOR_CASUAL')")
    public ResponseEntity<?> postularse(Authentication auth,
                                        @PathVariable Integer idTarea,
                                        @Valid @RequestBody PostulacionRequest req) {
        try {
            return ResponseEntity.ok(postulacionService.postularse(auth.getName(), idTarea, req));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/mis-postulaciones")
    @PreAuthorize("hasRole('CONSULTOR_CASUAL')")
    public ResponseEntity<?> misPostulaciones(Authentication auth) {
        try {
            return ResponseEntity.ok(postulacionService.misPostulaciones(auth.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{idPostulacion}/retirar")
    @PreAuthorize("hasRole('CONSULTOR_CASUAL')")
    public ResponseEntity<?> retirar(Authentication auth, @PathVariable Integer idPostulacion) {
        try {
            postulacionService.retirarPostulacion(auth.getName(), idPostulacion);
            return ResponseEntity.ok(Map.of("mensaje", "Postulación retirada correctamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/mis-adjudicadas")
    @PreAuthorize("hasRole('CONSULTOR_CASUAL')")
    public ResponseEntity<?> misAdjudicadas(Authentication auth) {
        try {
            return ResponseEntity.ok(postulacionService.misTareasAdjudicadas(auth.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/tarea/{idTarea}/iniciar")
    @PreAuthorize("hasRole('CONSULTOR_CASUAL')")
    public ResponseEntity<?> iniciarEjecucion(Authentication auth, @PathVariable Integer idTarea) {
        try {
            return ResponseEntity.ok(postulacionService.iniciarEjecucion(auth.getName(), idTarea));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/tarea/{idTarea}/entregar")
    @PreAuthorize("hasRole('CONSULTOR_CASUAL')")
    public ResponseEntity<?> registrarEntrega(Authentication auth, @PathVariable Integer idTarea) {
        try {
            return ResponseEntity.ok(postulacionService.registrarEntrega(auth.getName(), idTarea));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // --- RUTAS DEL OFERENTE (R10) ---
    @GetMapping("/tarea/{idTarea}/postulantes")
    @PreAuthorize("hasRole('OFERENTE')")
    public ResponseEntity<?> verPostulantes(Authentication auth, @PathVariable Integer idTarea) {
        try {
            return ResponseEntity.ok(postulacionService.listarPostulantesDeTarea(auth.getName(), idTarea));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/tarea/{idTarea}/adjudicar/{idPostulacion}")
    @PreAuthorize("hasRole('OFERENTE')")
    public ResponseEntity<?> adjudicar(Authentication auth,
                                       @PathVariable Integer idTarea,
                                       @PathVariable Integer idPostulacion) {
        try {
            return ResponseEntity.ok(postulacionService.adjudicarTarea(auth.getName(), idTarea, idPostulacion));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
