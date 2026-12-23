package com.mediaportal.dto.video;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Видео")
public record VideoResponse(
        @Schema(description = "Идентификатор", example = "1")
        Long id,

        @Schema(description = "Заголовок", example = "Spring Boot in 10 minutes")
        String title,

        @Schema(description = "URL видеофайла", example = "https://cdn.example.com/videos/spring-boot.mp4")
        String url,

        @Schema(description = "Длительность в секундах", example = "600")
        int durationSeconds) {
}
