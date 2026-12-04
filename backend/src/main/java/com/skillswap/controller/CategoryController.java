// CategoryController.java: Controlador para las categorías
package com.skillswap.controller;

import com.skillswap.dto.CategoryDtos;
import com.skillswap.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // controlador
@RequestMapping("/api/categories") // endpoint para las categorías
@RequiredArgsConstructor // constructor con parámetros
@Tag(name = "Categorías", description = "Catálogo de categorías de habilidades")
public class CategoryController {// clase que maneja las peticiones relacionadas con las categorías

    private final CategoryService categoryService;// servicio de categorías

    @GetMapping // endpoint para obtener todas las categorías
    @Operation(summary = "Listar todas las categorías") // anotación que describe la operación
    public ResponseEntity<List<CategoryDtos.CategoryResponse>> findAll() {// obtener todas las categorías
        return ResponseEntity.ok(categoryService.findAll());// retorna la respuesta del servicio de categorías
    }

    @PostMapping // endpoint para crear una categoría
    @PreAuthorize("hasRole('ADMIN')") // solo admin puede crear categorías
    @Operation(summary = "Crear categoría (Solo ADMIN)") // anotación que describe la operación
    public ResponseEntity<CategoryDtos.CategoryResponse> create(
            @Valid @RequestBody CategoryDtos.CategoryRequest request) {// crear una categoría
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(request));
    }

    @DeleteMapping("/{id}") // endpoint para eliminar una categoría
    @PreAuthorize("hasRole('ADMIN')") // solo admin puede eliminar categorías
    @Operation(summary = "Eliminar categoría (Solo ADMIN)") // anotación que describe la operación
    public ResponseEntity<Void> delete(@PathVariable Long id) {// eliminar una categoría
        categoryService.delete(id);// elimina la categoría
        return ResponseEntity.noContent().build();// retorna la respuesta del servicio de categorías
    }
}
