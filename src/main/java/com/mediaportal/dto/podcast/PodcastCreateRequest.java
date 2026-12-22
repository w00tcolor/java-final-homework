package com.mediaportal.dto.podcast;

import com.mediaportal.validation.UniqueEpisodeNumbers;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Input data for creating a podcast, optionally together with its first episodes.
 */
public record PodcastCreateRequest(
        @NotBlank @Size(max = 255) String title,
        @UniqueEpisodeNumbers List<@NotNull @Valid EpisodeRequest> episodes) {

    public PodcastCreateRequest {
        episodes = episodes == null ? List.of() : episodes;
    }
}
