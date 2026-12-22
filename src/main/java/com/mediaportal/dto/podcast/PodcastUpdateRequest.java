package com.mediaportal.dto.podcast;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Input data for updating podcast fields. Episodes are managed via {@code /api/podcasts/{id}/episodes}.
 */
public record PodcastUpdateRequest(
        @NotBlank @Size(max = 255) String title) {
}
