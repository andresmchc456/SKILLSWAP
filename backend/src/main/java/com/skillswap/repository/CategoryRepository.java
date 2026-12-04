//interfaz que define operaciones de base de datos para la entidad Category
package com.skillswap.repository;

import com.skillswap.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {// como puente entre la aplicacion y la base
                                                                           // de datos.
    Optional<Category> findByNameIgnoreCase(String name);// busca una categoria por nombre, ignorando mayusculas y
                                                         // minusculas

    boolean existsByNameIgnoreCase(String name);// verifica si existe una categoria por nombre, ignorando mayusculas y
                                                // minusculas
}