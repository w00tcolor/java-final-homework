package com.mediaportal.dto.video;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

/**
 * Input data for creating or updating a video.
 *
 * @param durationSeconds video length in seconds
 */
public record VideoRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @URL @Size(max = 2048) String url,
        @NotNull @Positive Integer durationSeconds) {
}
