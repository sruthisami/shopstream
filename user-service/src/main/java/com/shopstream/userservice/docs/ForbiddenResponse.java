package com.shopstream.userservice.docs;

import com.shopstream.userservice.exception.ApiError;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ApiResponse(responseCode = "403", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
public @interface ForbiddenResponse {

    @AliasFor(annotation = ApiResponse.class, attribute = "description")
    String description() default "The logged-in user's role is not allowed (code FORBIDDEN)";
}
