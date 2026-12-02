package ru.moskalenko.hr_platform.web.annotation;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import ru.moskalenko.hr_platform.shared.dto.ErrorResponse;

import java.lang.annotation.*;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@ApiResponse(
        responseCode = "409",
        description = "Конфликт данных",
        content = @Content(
                schema = @Schema(implementation = ErrorResponse.class),
                examples = @ExampleObject(
                        name = "Conflict Error",
                        value = """
                {
                  "timestamp": "2026-11-30T12:00:00.000Z",
                  "status": 409,
                  "error": "Conflict",
                  "message": "Конфликт данных",
                  "path": "string"
                }
            """
                )
        )
)
public @interface ApiConflictResponse {
}