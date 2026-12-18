package backend.controller;

import backend.dto.ReporteIncidenciaRequest;
import backend.dto.ResolverIncidenciaRequest;
import backend.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // --- ENDPOINT PARA QUE CUALQUIER USUARIO AUTENTICADO REPORTE UNA INCIDENCIA ---
    @PostMapping("/reportar")
    public ResponseEntity<?> reportarIncidencia(Authentication auth, @Valid @RequestBody ReporteIncidenciaRequest req) {
        try {
            return ResponseEntity.ok(adminService.crearReporte(auth.getName(), req));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // --- RUTAS EXCLUSIVAS DEL ADMINISTRADOR (R16 - R19 / Pantalla P5) ---
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> dashboard() {
        return ResponseEntity.ok(adminService.obtenerIndicadores());
    }

    @GetMapping("/usuarios")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> listarUsuarios(@RequestParam(required = false) String rol,
                                            @RequestParam(required = false) String estado,
                                            @RequestParam(required = false) String busqueda) {
        return ResponseEntity.ok(adminService.listarUsuarios(rol, estado, busqueda));
    }

    @PatchMapping("/usuarios/{idUsuario}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> cambiarEstadoUsuario(Authentication auth,
                                                  @PathVariable Integer idUsuario,
                                                  @RequestParam String estado) {
        try {
            adminService.cambiarEstadoCuenta(auth.getName(), idUsuario, estado);
            return ResponseEntity.ok(Map.of("mensaje", "Estado de usuario actualizado a " + estado));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/oferentes/{idOferente}/verificar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> verificarOferente(Authentication auth,
                                               @PathVariable Integer idOferente,
                                               @RequestParam Boolean verificado) {
        try {
            adminService.validarOferente(auth.getName(), idOferente, verificado);
            return ResponseEntity.ok(Map.of("mensaje", "Estado de verificación del oferente actualizado."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/tareas/{idTarea}/moderar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> darDeBajaTarea(Authentication auth,
                                            @PathVariable Integer idTarea,
                                            @RequestParam(defaultValue = "Incumplimiento de normas") String motivo) {
        try {
            adminService.darDeBajaPublicacion(auth.getName(), idTarea, motivo);
            return ResponseEntity.ok(Map.of("mensaje", "Publicación dada de baja por moderación."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/eventos")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> listarEventos(@RequestParam(required = false) String tipoEvento,
                                           @RequestParam(required = false) String estado) {
        return ResponseEntity.ok(adminService.listarEventosYLogs(tipoEvento, estado));
    }

    @PutMapping("/eventos/{idRegistro}/resolver")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> resolverIncidencia(Authentication auth,
                                                @PathVariable Integer idRegistro,
                                                @Valid @RequestBody ResolverIncidenciaRequest req) {
        try {
            adminService.resolverIncidencia(auth.getName(), idRegistro, req);
            return ResponseEntity.ok(Map.of("mensaje", "Incidencia actualizada correctamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
