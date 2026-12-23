package com.mediaportal.dto.article;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Статья")
public record ArticleResponse(
        @Schema(description = "Идентификатор", example = "1")
        Long id,

        @Schema(description = "Заголовок", example = "What is new in Spring Boot 4")
        String title,

        @Schema(description = "Текст статьи", example = "A short overview of the most important changes in the release.")
        String content,

        @Schema(description = "Автор", example = "Jane Doe")
        String author,

        @Schema(description = "Дата публикации", example = "2026-12-01T10:00:00Z")
        Instant publishedAt) {
}
