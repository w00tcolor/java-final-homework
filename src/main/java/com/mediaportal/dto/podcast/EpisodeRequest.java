package com.mediaportal.dto.podcast;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

@Schema(description = "Данные эпизода подкаста для создания или обновления")
public record EpisodeRequest(
        @Schema(description = "Номер эпизода, уникальный в пределах подкаста", example = "1")
        @NotNull @Positive Integer number,

        @Schema(description = "Заголовок", example = "Pilot")
        @NotBlank @Size(max = 255) String title,

        @Schema(description = "URL аудиофайла", example = "https://cdn.example.com/audio/pilot.mp3")
        @NotBlank @URL @Size(max = 2048) String audioUrl,

        @Schema(description = "Длительность в секундах", example = "1800")
        @NotNull @Positive Integer durationSeconds) {
}
