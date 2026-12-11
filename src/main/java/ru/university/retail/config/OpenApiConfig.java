package ru.university.retail.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {
  @Bean
  OpenAPI api() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Retail Sales and Inventory API")
                .version("1.0")
                .description("REST API магазина: каталог, остатки, продажи, аналитика и отчёты"))
        .components(
            new Components()
                .addSecuritySchemes(
                    "accessCookie",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.COOKIE)
                        .name("access_token")));
  }
}
