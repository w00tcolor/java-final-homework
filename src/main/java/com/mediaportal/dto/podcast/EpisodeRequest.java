package com.mediaportal.dto.podcast;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

/**
 * Input data for creating or updating a podcast episode.
 *
 * @param number          episode number, unique within the podcast
 * @param durationSeconds episode length in seconds
 */
public record EpisodeRequest(
        @NotNull @Positive Integer number,
        @NotBlank @Size(max = 255) String title,
        @NotBlank @URL @Size(max = 2048) String audioUrl,
        @NotNull @Positive Integer durationSeconds) {
}
