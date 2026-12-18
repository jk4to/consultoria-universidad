package backend.controller;

import backend.dto.ActualizarConsultorRequest;
import backend.dto.ActualizarOferenteRequest;
import backend.service.PerfilService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/perfiles")
@RequiredArgsConstructor
public class PerfilController {

    private final PerfilService perfilService;

    // --- ENDPOINTS DEL OFERENTE ---
    @GetMapping("/oferente/mi-perfil")
    @PreAuthorize("hasRole('OFERENTE')")
    public ResponseEntity<?> obtenerMiPerfilOferente(Authentication auth) {
        try {
            return ResponseEntity.ok(perfilService.miPerfilOferente(auth.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/oferente/mi-perfil")
    @PreAuthorize("hasRole('OFERENTE')")
    public ResponseEntity<?> actualizarMiPerfilOferente(Authentication auth, @Valid @RequestBody ActualizarOferenteRequest req) {
        try {
            return ResponseEntity.ok(perfilService.actualizarPerfilOferente(auth.getName(), req));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // --- ENDPOINTS DEL CONSULTOR CASUAL ---
    @GetMapping("/consultor/mi-perfil")
    @PreAuthorize("hasRole('CONSULTOR_CASUAL')")
    public ResponseEntity<?> obtenerMiPerfilConsultor(Authentication auth) {
        try {
            return ResponseEntity.ok(perfilService.miPerfilConsultor(auth.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/consultor/mi-perfil")
    @PreAuthorize("hasRole('CONSULTOR_CASUAL')")
    public ResponseEntity<?> actualizarMiPerfilConsultor(Authentication auth, @Valid @RequestBody ActualizarConsultorRequest req) {
        try {
            return ResponseEntity.ok(perfilService.actualizarPerfilConsultor(auth.getName(), req));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // --- CONSULTA DE PERFILES ENTRE ACTORES AUTENTICADOS ---
    @GetMapping("/consultor/{idConsultor}")
    public ResponseEntity<?> verPerfilConsultor(@PathVariable Integer idConsultor) {
        try {
            return ResponseEntity.ok(perfilService.verConsultorPorId(idConsultor));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/oferente/{idOferente}")
    public ResponseEntity<?> verPerfilOferente(@PathVariable Integer idOferente) {
        try {
            return ResponseEntity.ok(perfilService.verOferentePorId(idOferente));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
