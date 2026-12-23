package com.mediaportal.config;

import com.mediaportal.dto.ErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    /*
     * Reusable error responses. Controllers reference them by name,
     * e.g. @ApiResponse(responseCode = "404", ref = NOT_FOUND), instead of repeating the error schema.
     */
    public static final String BAD_REQUEST = "BadRequest";
    public static final String NOT_FOUND = "NotFound";
    public static final String CONFLICT = "Conflict";

    @Bean
    public OpenAPI mediaPortalOpenApi() {
        Components components = new Components()
                .addResponses(BAD_REQUEST, errorResponse(
                        "Некорректный запрос: ошибки валидации (список в fieldErrors), неверный JSON или параметр"))
                .addResponses(NOT_FOUND, errorResponse("Запрашиваемый объект не найден"))
                .addResponses(CONFLICT, errorResponse(
                        "Запрос конфликтует с сохранёнными данными, например номер эпизода уже занят"));
        // readAll also registers nested types used by ErrorResponse (FieldViolation).
        ModelConverters.getInstance().readAll(ErrorResponse.class).forEach(components::addSchemas);

        return new OpenAPI()
                .info(new Info()
                        .title("Media Portal CMS API")
                        .description("API системы управления контентом мультиформатного медиапортала: "
                                + "статьи, видео и подкасты с эпизодами. "
                                + "Все ошибки возвращаются в едином формате ErrorResponse.")
                        .version("v1"))
                .components(components);
    }

    private static ApiResponse errorResponse(String description) {
        Schema<?> errorSchema = new Schema<>().$ref(ErrorResponse.class.getSimpleName());
        return new ApiResponse()
                .description(description)
                .content(new Content().addMediaType(
                        org.springframework.http.MediaType.APPLICATION_JSON_VALUE,
                        new MediaType().schema(errorSchema)));
    }
}
