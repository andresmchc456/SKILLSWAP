// tabla de categorias de habilidades

package com.skillswap.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity // sirve para indicar que esta clase es una entidad de persistencia
@Table(name = "categories") // sirve para indicar el nombre de la tabla en la base de datos
@Getter // sirve para generar los metodos getter
@Setter // sirve para generar los metodos setter
@NoArgsConstructor // sirve para generar un constructor sin argumentos
@AllArgsConstructor // sirve para generar un constructor con todos los argumentos
@Builder
public class Category {

    @Id // sirve para indicar que este es el id de la tabla
    @GeneratedValue(strategy = GenerationType.IDENTITY) // sirve para generar el id automaticamente
    private Long id;// sirve para indicar que este es el id de la tabla

    @Column(nullable = false, unique = true, length = 80) // sirve para indicar que este campo es obligatorio, unico y
                                                          // tiene una longitud maxima
    private String name;// sirve para indicar el nombre de la categoria

    @Column(length = 255) // sirve para indicar que este campo tiene una longitud maxima
    private String description;// sirve para indicar la descripcion de la categoria

    @Column(length = 50) // sirve para indicar que este campo tiene una longitud maxima
    private String icon;// sirve para indicar el icono de la categoria
}
