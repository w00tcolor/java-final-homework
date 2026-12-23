package com.mediaportal.dto.podcast;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Подкаст с эпизодами")
public record PodcastResponse(
        @Schema(description = "Идентификатор", example = "1")
        Long id,

        @Schema(description = "Заголовок", example = "Backend Talks")
        String title,

        @Schema(description = "Эпизоды, отсортированные по номеру")
        List<EpisodeResponse> episodes) {
}
