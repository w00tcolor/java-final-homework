package com.mediaportal.dto.podcast;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Эпизод подкаста")
public record EpisodeResponse(
        @Schema(description = "Идентификатор", example = "1")
        Long id,

        @Schema(description = "Номер эпизода", example = "1")
        int number,

        @Schema(description = "Заголовок", example = "Pilot")
        String title,

        @Schema(description = "URL аудиофайла", example = "https://cdn.example.com/audio/pilot.mp3")
        String audioUrl,

        @Schema(description = "Длительность в секундах", example = "1800")
        int durationSeconds) {
}
