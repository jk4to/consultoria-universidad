package backend.controller;

import backend.dto.TareaRequest;
import backend.service.TareaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tareas")
@RequiredArgsConstructor
public class TareaController {

    private final TareaService tareaService;

    // --- RUTAS PÚBLICAS (Catálogo y búsqueda R8 / Pantalla P1 y P3) ---
    @GetMapping("/publicas")
    public ResponseEntity<?> listarDisponibles(
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false) Integer minHoras,
            @RequestParam(required = false) Integer maxHoras) {
        return ResponseEntity.ok(tareaService.buscarTareasDisponibles(busqueda, minHoras, maxHoras));
    }

    @GetMapping("/publicas/{idTarea}")
    public ResponseEntity<?> verDetalle(@PathVariable Integer idTarea) {
        try {
            return ResponseEntity.ok(tareaService.obtenerDetallePublico(idTarea));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // --- RUTAS PROTEGIDAS DEL OFERENTE (R6 y R7 / Pantalla P2) ---
    @PostMapping
    @PreAuthorize("hasRole('OFERENTE')")
    public ResponseEntity<?> publicar(Authentication auth, @Valid @RequestBody TareaRequest req) {
        try {
            return ResponseEntity.ok(tareaService.publicarTarea(auth.getName(), req));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/mis-publicaciones")
    @PreAuthorize("hasRole('OFERENTE')")
    public ResponseEntity<?> misPublicaciones(Authentication auth) {
        try {
            return ResponseEntity.ok(tareaService.misPublicaciones(auth.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{idTarea}")
    @PreAuthorize("hasRole('OFERENTE')")
    public ResponseEntity<?> editar(Authentication auth, @PathVariable Integer idTarea, @Valid @RequestBody TareaRequest req) {
        try {
            return ResponseEntity.ok(tareaService.editarTarea(auth.getName(), idTarea, req));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{idTarea}/cerrar")
    @PreAuthorize("hasRole('OFERENTE')")
    public ResponseEntity<?> cerrar(Authentication auth, @PathVariable Integer idTarea) {
        try {
            tareaService.cerrarConvocatoria(auth.getName(), idTarea);
            return ResponseEntity.ok(Map.of("mensaje", "Convocatoria cerrada/cancelada correctamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
