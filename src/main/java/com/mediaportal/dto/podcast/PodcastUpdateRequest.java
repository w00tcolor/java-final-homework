package com.mediaportal.dto.podcast;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Данные для обновления подкаста. Эпизоды изменяются через /api/podcasts/{podcastId}/episodes")
public record PodcastUpdateRequest(
        @Schema(description = "Заголовок", example = "Backend Talks: Season 2")
        @NotBlank @Size(max = 255) String title) {
}
