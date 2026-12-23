package com.mediaportal.dto.video;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

@Schema(description = "Данные видео для создания или обновления")
public record VideoRequest(
        @Schema(description = "Заголовок", example = "Spring Boot in 10 minutes")
        @NotBlank @Size(max = 255) String title,

        @Schema(description = "URL видеофайла", example = "https://cdn.example.com/videos/spring-boot.mp4")
        @NotBlank @URL @Size(max = 2048) String url,

        @Schema(description = "Длительность в секундах", example = "600")
        @NotNull @Positive Integer durationSeconds) {
}
