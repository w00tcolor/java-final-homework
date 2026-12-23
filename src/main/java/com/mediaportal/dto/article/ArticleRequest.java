package com.mediaportal.dto.article;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

@Schema(description = "Данные статьи для создания или обновления")
public record ArticleRequest(
        @Schema(description = "Заголовок", example = "What is new in Spring Boot 4")
        @NotBlank @Size(max = 255) String title,

        @Schema(description = "Текст статьи", example = "A short overview of the most important changes in the release.")
        @NotBlank String content,

        @Schema(description = "Автор", example = "Jane Doe")
        @NotBlank @Size(max = 255) String author,

        @Schema(description = "Дата публикации (ISO-8601). Необязательна: при создании по умолчанию берётся "
                + "текущее время, при обновлении сохраняется прежняя дата", example = "2026-12-01T10:00:00Z")
        Instant publishedAt) {
}
