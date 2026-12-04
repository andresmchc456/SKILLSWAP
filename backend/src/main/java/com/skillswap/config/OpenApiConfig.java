//configura la documentacion de la api

package com.skillswap.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {// configuarar la documentacion de la api

        // BEAN componente o clase reutilizable que suele usarse en el ecosistema Java
        // para encapsular datos o lógica de negocio siguiendo convenciones o siendo
        // gestionado por un contenedor
        @Bean // crea un bean de tipo OpenAPI
        public OpenAPI skillSwapOpenAPI() {
                final String securitySchemeName = "bearerAuth";
                return new OpenAPI()
                                .info(new Info()
                                                .title("SkillSwap API")
                                                .description("API REST para intercambio de habilidades entre usuarios")
                                                .version("1.0.0"))
                                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                                .components(new Components()
                                                .addSecuritySchemes(securitySchemeName,
                                                                new SecurityScheme()
                                                                                .name(securitySchemeName)
                                                                                .type(SecurityScheme.Type.HTTP)
                                                                                .scheme("bearer")
                                                                                .bearerFormat("JWT")));
        }
}
