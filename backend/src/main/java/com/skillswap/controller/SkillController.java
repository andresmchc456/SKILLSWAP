package com.skillswap.controller;

import com.skillswap.dto.SkillDtos;
import com.skillswap.entity.SkillLevel;
import com.skillswap.entity.SkillType;
import com.skillswap.service.SkillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST encargado de gestionar las publicaciones de habilidades
 * (ofrecidas o buscadas), su búsqueda con filtros, reportes y moderación.
 */
@RestController // Expone endpoints REST y serializa las respuestas en formato JSON
@RequestMapping("/api/skills") // Ruta base para todos los endpoints de habilidades
@RequiredArgsConstructor // Genera constructor con los campos final (inyección de dependencias)
@Tag(name = "Habilidades", description = "Publicación y búsqueda de habilidades ofrecidas o buscadas")
public class SkillController {

    private final SkillService skillService;

    /**
     * Busca habilidades aplicando filtros opcionales (endpoint público).
     * Ejemplo: GET /api/skills?categoryId=1&type=OFFER&level=ADVANCED&search=java
     */
    @GetMapping
    @Operation(summary = "Buscar habilidades con filtros opcionales")
    public ResponseEntity<List<SkillDtos.SkillResponse>> search(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) SkillType type,
            @RequestParam(required = false) SkillLevel level,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(skillService.search(categoryId, type, level, search));
    }

    /**
     * Lista únicamente las habilidades creadas por el usuario autenticado.
     * Requiere token JWT válido (extrae el email desde @AuthenticationPrincipal).
     */
    @GetMapping("/mine")
    @Operation(summary = "Listar mis habilidades publicadas")
    public ResponseEntity<List<SkillDtos.SkillResponse>> findMine(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(skillService.findMySkills(userDetails.getUsername()));
    }

    /**
     * Lista las habilidades publicadas por un usuario específico (para su perfil público).
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Listar habilidades publicadas por un usuario específico")
    public ResponseEntity<List<SkillDtos.SkillResponse>> findByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(skillService.findByUserId(userId));
    }

    /**
     * Crea y publica una nueva habilidad asociada al usuario autenticado.
     * @Valid ejecuta las validaciones del DTO SkillRequest antes de entrar al método.
     * Retorna HTTP 201 (Created).
     */
    @PostMapping
    @Operation(summary = "Publicar una nueva habilidad")
    public ResponseEntity<SkillDtos.SkillResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SkillDtos.SkillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(skillService.create(userDetails.getUsername(), request));
    }

    /**
     * Actualiza una habilidad existente.
     * El servicio valida que el usuario autenticado sea el propietario (o ADMIN).
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una habilidad propia")
    public ResponseEntity<SkillDtos.SkillResponse> update(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SkillDtos.SkillRequest request) {
        return ResponseEntity.ok(skillService.update(id, userDetails.getUsername(), request));
    }

    /**
     * Elimina una habilidad por su ID.
     * Solo puede eliminarla su autor o un usuario con rol ROLE_ADMIN.
     * Retorna HTTP 204 (No Content).
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una habilidad propia (o cualquier publicación siendo ADMIN)")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        skillService.delete(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    /**
     * Permite a un usuario autenticado reportar una publicación ajena indicando el motivo.
     */
    @PostMapping("/{id}/report")
    @Operation(summary = "Reportar una publicación inapropiada")
    public ResponseEntity<SkillDtos.SkillResponse> report(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SkillDtos.ReportSkillRequest request) {
        return ResponseEntity.ok(skillService.reportSkill(id, userDetails.getUsername(), request.reason()));
    }

    /**
     * Lista todas las publicaciones que han sido reportadas para revisión.
     * Acceso restringido exclusivamente a administradores (ROLE_ADMIN).
     */
    @GetMapping("/reported")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar publicaciones reportadas (Solo ADMIN)")
    public ResponseEntity<List<SkillDtos.SkillResponse>> findReported() {
        return ResponseEntity.ok(skillService.findReportedSkills());
    }

    /**
     * Descarta el reporte de una publicación si el administrador considera que no infringe normas.
     * Acceso restringido exclusivamente a administradores (ROLE_ADMIN).
     */
    @PatchMapping("/{id}/dismiss-report")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Descartar reporte de una publicación (Solo ADMIN)")
    public ResponseEntity<SkillDtos.SkillResponse> dismissReport(@PathVariable Long id) {
        return ResponseEntity.ok(skillService.dismissReport(id));
    }
}
