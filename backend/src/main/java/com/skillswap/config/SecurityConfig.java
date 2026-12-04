//paquete donde se encuentra la clase security config

package com.skillswap.config;

import com.skillswap.security.CustomUserDetailsService;
import com.skillswap.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration // le dice a spring que esta clase es una configuracion
@EnableWebSecurity // le dice a spring que esta clase es una configuracion de seguridad
@EnableMethodSecurity // le dice a spring que esta clase es una configuracion de seguridad
@RequiredArgsConstructor // le dice a spring que esta clase es una configuracion de seguridad
public class SecurityConfig {// clase que configura la seguridad de la aplicacion

    // JwtAuthenticationFilter: clase que filtra el token jwt
    private final JwtAuthenticationFilter jwtAuthenticationFilter; // filtro que autentica el token jwt
    private final CustomUserDetailsService userDetailsService; // servicio que autentica el usuario
    private final CorsConfigurationSource corsConfigurationSource; // configuracion de cors

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {// configuracion de la seguridad
        // jwt: JSON Web Token
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))//
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))// Manejo de
                                                                                                     // excepciones
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/skills/mine").authenticated()// GET /api/skills/mine:
                                                                                            // list
                        .requestMatchers(HttpMethod.GET, "/api/skills/reported").hasRole("ADMIN")//
                        .requestMatchers(HttpMethod.GET, "/api/categories/**", "/api/skills/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/categories/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/categories/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {// provider que autentica el usuario
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {// password encoder BcryptPasswordEncoder es un algoritmo de hash de
                                              // contraseñas
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {// authentication
                                                                                                             // manager
        return config.getAuthenticationManager();
    }
}
