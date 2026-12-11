package cl.duoc.atlas.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentación OpenAPI publicada en /docs (Swagger UI) y /v3/api-docs. */
@Configuration
public class OpenApiConfig {

  private static final String ESQUEMA = "bearer-jwt";

  @Bean
  public OpenAPI atlasOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("API Atlas - CreaLab SpA")
                .version("2.0.0")
                .description(
                    "Gestión de clientes, contratos, usuarios y auditoría. Inicie sesión en"
                        + " /api/v1/auth/login y use el botón Authorize con el accessToken."))
        .addSecurityItem(new SecurityRequirement().addList(ESQUEMA))
        .components(
            new Components()
                .addSecuritySchemes(
                    ESQUEMA,
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
  }
}
