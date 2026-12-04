// para crear, actualizar y obtener categorías
package com.skillswap.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CategoryDtos {

        public record CategoryRequest(
                        @NotBlank(message = "El nombre de la categoría es obligatorio") @Size(max = 80) String name,
                        @Size(max = 255) String description,
                        @Size(max = 50) String icon) {
        }

        public record CategoryResponse(
                        Long id,
                        String name,
                        String description,
                        String icon) {
        }
}
