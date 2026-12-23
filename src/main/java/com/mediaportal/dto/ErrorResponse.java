package com.mediaportal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

@Schema(description = "Единый формат ответа об ошибке")
public record ErrorResponse(
        @Schema(description = "Время возникновения ошибки", example = "2026-12-01T10:00:00Z")
        Instant timestamp,

        @Schema(description = "HTTP-статус", example = "404")
        int status,

        @Schema(description = "Название HTTP-статуса", example = "Not Found")
        String error,

        @Schema(description = "Описание ошибки", example = "Article with id 42 not found")
        String message,

        @Schema(description = "Путь запроса", example = "/api/articles/42")
        String path,

        @Schema(description = "Ошибки валидации по полям; пустой список, если ошибка не связана с полями запроса")
        List<FieldViolation> fieldErrors) {

    @Schema(description = "Ошибка валидации поля")
    public record FieldViolation(
            @Schema(description = "Путь к полю в теле запроса", example = "title")
            String field,

            @Schema(description = "Описание нарушения", example = "must not be blank")
            String message) {
    }
}
