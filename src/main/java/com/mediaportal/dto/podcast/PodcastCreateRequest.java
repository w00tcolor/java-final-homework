package com.mediaportal.dto.podcast;

import com.mediaportal.validation.UniqueEpisodeNumbers;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

@Schema(description = "Данные для создания подкаста, при необходимости сразу с эпизодами")
public record PodcastCreateRequest(
        @Schema(description = "Заголовок", example = "Backend Talks")
        @NotBlank @Size(max = 255) String title,

        @Schema(description = "Эпизоды подкаста; необязательно. Номера эпизодов не должны повторяться")
        @UniqueEpisodeNumbers List<@NotNull @Valid EpisodeRequest> episodes) {

    public PodcastCreateRequest {
        episodes = episodes == null ? List.of() : episodes;
    }
}
