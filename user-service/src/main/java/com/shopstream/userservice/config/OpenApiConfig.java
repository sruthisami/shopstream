package com.shopstream.userservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";

    private static final String DESCRIPTION = """
            Registration, login and profile management.

            ## Errors
            Every error response has the `ApiError` shape. Branch on its `code`, not on `message`.
            Unknown URLs (404), wrong HTTP methods (405) and wrong content types (415) use it too.

            | code | status | meaning |
            |---|---|---|
            | `VALIDATION_FAILED` | 400 | Body failed validation; see `fieldErrors` |
            | `MALFORMED_JSON` | 400 | Body is missing or not parseable JSON |
            | `INVALID_PARAMETER` | 400 | A request parameter is invalid |
            | `UNAUTHORIZED` | 401 | Missing, invalid or expired token |
            | `INVALID_CREDENTIALS` | 401 | Wrong email or password |
            | `FORBIDDEN` | 403 | The logged-in user's role is not allowed |
            | `ENDPOINT_NOT_FOUND` | 404 | No such URL |
            | `METHOD_NOT_ALLOWED` | 405 | URL exists but not for this HTTP method |
            | `EMAIL_ALREADY_REGISTERED` | 409 | That email already has an account |
            | `DATA_CONFLICT` | 409 | Rare fallback for other database conflicts |
            | `UNSUPPORTED_MEDIA_TYPE` | 415 | Body must be `application/json` |
            | `INTERNAL_ERROR` | 500 | Unexpected server error; details are only in the server log |
            """;

    // @NotBlank forbids an empty string, but swagger-core does not turn it into minLength and
    // @Size(max = ...) reports minLength 0, so state it explicitly to match the contract.
    @Bean
    public OpenApiCustomizer nonBlankFullName() {
        return openApi -> {
            for (String schemaName : List.of("RegisterRequest", "UpdateProfileRequest")) {
                Schema<?> schema = openApi.getComponents().getSchemas().get(schemaName);
                if (schema != null && schema.getProperties() != null && schema.getProperties().get("fullName") != null) {
                    schema.getProperties().get("fullName").setMinLength(1);
                }
            }
        };
    }

    @Bean
    public OpenAPI userServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("ShopStream User Service API")
                        .version("v1")
                        .description(DESCRIPTION))
                .addServersItem(new Server().url("http://localhost:8081"))
                .addTagsItem(new Tag().name("Auth"))
                .addTagsItem(new Tag().name("Users"))
                .components(new Components().addSecuritySchemes(BEARER_AUTH,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
