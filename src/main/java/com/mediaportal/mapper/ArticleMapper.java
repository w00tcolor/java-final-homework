package com.mediaportal.mapper;

import com.mediaportal.dto.article.ArticleRequest;
import com.mediaportal.dto.article.ArticleResponse;
import com.mediaportal.entity.Article;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class ArticleMapper {

    public Article toEntity(ArticleRequest request, Instant publishedAt) {
        return new Article(request.title(), request.content(), request.author(), publishedAt);
    }

    public void updateEntity(Article article, ArticleRequest request, Instant publishedAt) {
        article.setTitle(request.title());
        article.setContent(request.content());
        article.setAuthor(request.author());
        article.setPublishedAt(publishedAt);
    }

    public ArticleResponse toResponse(Article article) {
        return new ArticleResponse(
                article.getId(),
                article.getTitle(),
                article.getContent(),
                article.getAuthor(),
                article.getPublishedAt());
    }
}
