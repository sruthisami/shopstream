package com.shopstream.productservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String DESCRIPTION = """
            Products and categories for the ShopStream platform.

            ## Errors
            Every error response has the `ApiError` shape. Branch on its `code`, not on `message`.
            Unknown URLs (404) and wrong HTTP methods (405) use it too.

            | code | status | meaning |
            |---|---|---|
            | `VALIDATION_FAILED` | 400 | Body failed validation; see `fieldErrors` |
            | `MALFORMED_JSON` | 400 | Body is missing or not parseable JSON |
            | `INVALID_SORT_FIELD` | 400 | `sort` names a field that cannot be sorted on |
            | `INVALID_PARAMETER` | 400 | A path or query parameter has the wrong type |
            | `INVALID_CATEGORY` | 400 | `categoryId` does not exist |
            | `RESOURCE_NOT_FOUND` | 404 | The product or category does not exist |
            | `ENDPOINT_NOT_FOUND` | 404 | No such URL |
            | `METHOD_NOT_ALLOWED` | 405 | URL exists but not for this HTTP method |
            | `UNSUPPORTED_MEDIA_TYPE` | 415 | Body must be `application/json` |
            | `CATEGORY_ALREADY_EXISTS` | 409 | A category with this name exists |
            | `CATEGORY_IN_USE` | 409 | Category still has products, so it cannot be deleted |
            | `DATA_CONFLICT` | 409 | Rare fallback for other database conflicts |
            | `INTERNAL_ERROR` | 500 | Unexpected server error; details are only in the server log |
            """;

    @Bean
    public OpenAPI productServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("ShopStream Product Service API")
                .version("v1")
                .description(DESCRIPTION));
    }

    // Cross-cutting errors are added here once instead of on every controller method.
    @Bean
    public OperationCustomizer commonErrorResponses() {
        return (operation, handlerMethod) -> {
            ApiResponses responses = operation.getResponses();
            if (operation.getRequestBody() != null) {
                responses.putIfAbsent("415", error("Content type is not application/json"));
            }
            boolean hasPathParam = operation.getParameters() != null
                    && operation.getParameters().stream().anyMatch(p -> "path".equals(p.getIn()));
            if (hasPathParam) {
                responses.putIfAbsent("400", error("Path parameter has the wrong type (e.g. a non-numeric id)"));
            }
            responses.putIfAbsent("405", error("HTTP method not supported for this URL"));
            return operation;
        };
    }

    private ApiResponse error(String description) {
        Schema<?> apiError = new Schema<>().$ref("#/components/schemas/ApiError");
        return new ApiResponse().description(description)
                .content(new Content().addMediaType("application/json", new MediaType().schema(apiError)));
    }
}
