package com.mediaportal.dto.article;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

/**
 * Input data for creating or updating an article.
 *
 * @param publishedAt publication date; optional: defaults to the current time on creation
 *                    and keeps the stored value on update
 */
public record ArticleRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank String content,
        @NotBlank @Size(max = 255) String author,
        Instant publishedAt) {
}
