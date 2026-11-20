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
@ApiResponse(responseCode = "401", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
public @interface UnauthorizedResponse {

    @AliasFor(annotation = ApiResponse.class, attribute = "description")
    String description() default "Missing, invalid or expired token (code UNAUTHORIZED)";
}
