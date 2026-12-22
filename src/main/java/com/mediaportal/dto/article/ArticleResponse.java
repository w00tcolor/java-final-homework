package com.mediaportal.dto.article;

import java.time.Instant;

public record ArticleResponse(
        Long id,
        String title,
        String content,
        String author,
        Instant publishedAt) {
}
