// inicializa los datos de la base de datos

package com.skillswap.config;

import com.skillswap.entity.Category;
import com.skillswap.entity.Role;
import com.skillswap.entity.User;
import com.skillswap.repository.CategoryRepository;
import com.skillswap.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {// clase que se ejecuta al iniciar la aplicacion

    private final CategoryRepository categoryRepository; // repositorio de categorias
    private final UserRepository userRepository; // repositorio de usuarios
    private final PasswordEncoder passwordEncoder; // codificador de contraseñas

    @Override // se ejecuta al iniciar la aplicacion
    public void run(String... args) {
        if (categoryRepository.count() == 0) {// si no hay categorias
            categoryRepository.saveAll(List.of(
                    Category.builder().name("Programación")
                            .description("Desarrollo web, móvil, backend, bases de datos y DevOps").icon("code")
                            .build(),
                    Category.builder().name("Idiomas")
                            .description("Práctica conversacional, gramática y preparación de exámenes")
                            .icon("languages").build(),
                    Category.builder().name("Diseño UX/UI")
                            .description("Figma, prototipado, diseño de interfaces y experiencia de usuario")
                            .icon("palette").build(),
                    Category.builder().name("Música")
                            .description("Guitarra, piano, teoría musical y producción de audio").icon("music").build(),
                    Category.builder().name("Marketing Digital")
                            .description("SEO, redes sociales, analítica y estrategia de contenidos").icon("megaphone")
                            .build(),
                    Category.builder().name("Cocina")
                            .description("Repostería, cocina internacional y técnicas culinarias").icon("utensils")
                            .build(),
                    Category.builder().name("Ciencia de Datos")
                            .description("Python, SQL, análisis de datos y machine learning").icon("bar-chart").build(),
                    Category.builder().name("Finanzas Personales")
                            .description("Presupuestos, ahorro e inversión básica").icon("wallet").build()));
        }

        if (userRepository.count() == 0) {// si no hay usuarios
            String demoHash = passwordEncoder.encode("password");// codifica la contraseña
            userRepository.saveAll(List.of(
                    User.builder()
                            .name("Admin SkillSwap")
                            .email("admin@skillswap.dev")
                            .passwordHash(demoHash)
                            .bio("Administrador de la plataforma SkillSwap.")
                            .location("Madrid, España")
                            .role(Role.ROLE_ADMIN)
                            .avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=Admin")
                            .build(),
                    User.builder()
                            .name("Laura Méndez")
                            .email("laura@skillswap.dev")
                            .passwordHash(demoHash)
                            .bio("Desarrolladora Full Stack apasionada por Java, React y aprender inglés.")
                            .location("Bogotá, Colombia")
                            .role(Role.ROLE_USER)
                            .avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=Laura")
                            .build(),
                    User.builder()
                            .name("Carlos Ruiz")
                            .email("carlos@skillswap.dev")
                            .passwordHash(demoHash)
                            .bio("Diseñador UX/UI y guitarrista aficionado buscando aprender Spring Boot.")
                            .location("Ciudad de México, México")
                            .role(Role.ROLE_USER)
                            .avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=Carlos")
                            .build()));
        }
    }
}
