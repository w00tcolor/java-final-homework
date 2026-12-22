package com.mediaportal.service;

import com.mediaportal.dto.article.ArticleRequest;
import com.mediaportal.dto.article.ArticleResponse;
import com.mediaportal.entity.Article;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.ArticleMapper;
import com.mediaportal.repository.ArticleRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ArticleService {

    static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "publishedAt", "id");

    private final ArticleRepository articleRepository;
    private final ArticleMapper articleMapper;
    private final Clock clock;

    public ArticleService(ArticleRepository articleRepository, ArticleMapper articleMapper, Clock clock) {
        this.articleRepository = articleRepository;
        this.articleMapper = articleMapper;
        this.clock = clock;
    }

    public List<ArticleResponse> findAll() {
        return articleRepository.findAll(NEWEST_FIRST).stream()
                .map(articleMapper::toResponse)
                .toList();
    }

    public ArticleResponse findById(Long id) {
        return articleMapper.toResponse(getArticle(id));
    }

    /**
     * Creates an article. If no publication date is given, the article is published now.
     */
    @Transactional
    public ArticleResponse create(ArticleRequest request) {
        Instant publishedAt = Objects.requireNonNullElseGet(request.publishedAt(), this::currentTime);
        Article saved = articleRepository.save(articleMapper.toEntity(request, publishedAt));
        return articleMapper.toResponse(saved);
    }

    /**
     * Replaces the article fields. If no publication date is given, the stored one is kept.
     */
    @Transactional
    public ArticleResponse update(Long id, ArticleRequest request) {
        Article article = getArticle(id);
        Instant publishedAt = Objects.requireNonNullElse(request.publishedAt(), article.getPublishedAt());
        articleMapper.updateEntity(article, request, publishedAt);
        return articleMapper.toResponse(article);
    }

    @Transactional
    public void delete(Long id) {
        articleRepository.delete(getArticle(id));
    }

    /**
     * Current time truncated to seconds, so the returned value matches what the database stores.
     */
    private Instant currentTime() {
        return Instant.now(clock).truncatedTo(ChronoUnit.SECONDS);
    }

    private Article getArticle(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article", id));
    }
}
