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

@RestController
@RequestMapping("/api/skills")
@RequiredArgsConstructor
@Tag(name = "Habilidades", description = "Publicación y búsqueda de habilidades ofrecidas o buscadas")
public class SkillController {

    private final SkillService skillService;

    @GetMapping
    @Operation(summary = "Buscar habilidades con filtros opcionales")
    public ResponseEntity<List<SkillDtos.SkillResponse>> search(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) SkillType type,
            @RequestParam(required = false) SkillLevel level,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(skillService.search(categoryId, type, level, search));
    }

    @GetMapping("/mine")
    @Operation(summary = "Listar mis habilidades publicadas")
    public ResponseEntity<List<SkillDtos.SkillResponse>> findMine(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(skillService.findMySkills(userDetails.getUsername()));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Listar habilidades publicadas por un usuario específico")
    public ResponseEntity<List<SkillDtos.SkillResponse>> findByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(skillService.findByUserId(userId));
    }

    @PostMapping
    @Operation(summary = "Publicar una nueva habilidad")
    public ResponseEntity<SkillDtos.SkillResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SkillDtos.SkillRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(skillService.create(userDetails.getUsername(), request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una habilidad propia")
    public ResponseEntity<SkillDtos.SkillResponse> update(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SkillDtos.SkillRequest request
    ) {
        return ResponseEntity.ok(skillService.update(id, userDetails.getUsername(), request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una habilidad propia (o cualquier publicación siendo ADMIN)")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        skillService.delete(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/report")
    @Operation(summary = "Reportar una publicación inapropiada")
    public ResponseEntity<SkillDtos.SkillResponse> report(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SkillDtos.ReportSkillRequest request
    ) {
        return ResponseEntity.ok(skillService.reportSkill(id, userDetails.getUsername(), request.reason()));
    }

    @GetMapping("/reported")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar publicaciones reportadas (Solo ADMIN)")
    public ResponseEntity<List<SkillDtos.SkillResponse>> findReported() {
        return ResponseEntity.ok(skillService.findReportedSkills());
    }

    @PatchMapping("/{id}/dismiss-report")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Descartar reporte de una publicación (Solo ADMIN)")
    public ResponseEntity<SkillDtos.SkillResponse> dismissReport(@PathVariable Long id) {
        return ResponseEntity.ok(skillService.dismissReport(id));
    }
}
