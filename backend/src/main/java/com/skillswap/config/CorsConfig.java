// configuracion de las rutas para que el frontend pueda acceder al backend

package com.skillswap.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class CorsConfig {

    @Value("${app.cors.allowed-origins}") // configuracion de la url del frontend que esta en el archivo application.yml
    private String allowedOrigins;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {// metodo que configura las rutas
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.stream(allowedOrigins.split(",")).map(String::trim).toList()); // se
                                                                                                              // define
                                                                                                              // las
                                                                                                              // rutas
                                                                                                              // que
                                                                                                              // pueden
                                                                                                              // acceder
                                                                                                              // al
                                                                                                              // backend
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")); // se definen los
                                                                                                      // metodos que
                                                                                                      // pueden acceder
                                                                                                      // al backend
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept")); // se definen los headers
                                                                                             // que pueden acceder al
                                                                                             // backend
        configuration.setAllowCredentials(true); // se permite el envio de cookies

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource(); // se crea la configuracion
        source.registerCorsConfiguration("/**", configuration); // se registra la configuracion para todas las rutas
        return source;// se devuelve la configuracion
    }
}
