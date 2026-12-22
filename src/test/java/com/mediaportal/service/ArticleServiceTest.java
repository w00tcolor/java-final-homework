package com.mediaportal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mediaportal.dto.article.ArticleRequest;
import com.mediaportal.dto.article.ArticleResponse;
import com.mediaportal.entity.Article;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.ArticleMapper;
import com.mediaportal.repository.ArticleRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-01T10:00:00.123456789Z");
    private static final Instant NOW_IN_SECONDS = Instant.parse("2026-12-01T10:00:00Z");
    private static final Instant PUBLISHED_AT = Instant.parse("2026-11-20T08:30:00Z");

    @Mock
    private ArticleRepository articleRepository;

    private ArticleService articleService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(NOW, ZoneOffset.UTC);
        articleService = new ArticleService(articleRepository, new ArticleMapper(), fixedClock);
    }

    @Test
    void findAllReturnsArticlesSortedNewestFirst() {
        Article newer = article(2L, "Newer", NOW);
        Article older = article(1L, "Older", PUBLISHED_AT);
        when(articleRepository.findAll(ArticleService.NEWEST_FIRST)).thenReturn(List.of(newer, older));

        List<ArticleResponse> result = articleService.findAll();

        assertThat(result).extracting(ArticleResponse::id).containsExactly(2L, 1L);
    }

    @Test
    void findByIdReturnsArticle() {
        when(articleRepository.findById(1L)).thenReturn(Optional.of(article(1L, "Title", PUBLISHED_AT)));

        ArticleResponse result = articleService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Title");
        assertThat(result.publishedAt()).isEqualTo(PUBLISHED_AT);
    }

    @Test
    void findByIdThrowsWhenArticleDoesNotExist() {
        when(articleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Article with id 99 not found");
    }

    @Test
    void createKeepsProvidedPublicationDate() {
        when(articleRepository.save(any(Article.class))).thenAnswer(invocation -> withId(invocation.getArgument(0), 1L));

        ArticleResponse result = articleService.create(new ArticleRequest("Title", "Text", "Author", PUBLISHED_AT));

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Title");
        assertThat(result.content()).isEqualTo("Text");
        assertThat(result.author()).isEqualTo("Author");
        assertThat(result.publishedAt()).isEqualTo(PUBLISHED_AT);
    }

    @Test
    void createUsesCurrentTimeInSecondsWhenPublicationDateIsMissing() {
        when(articleRepository.save(any(Article.class))).thenAnswer(invocation -> withId(invocation.getArgument(0), 1L));

        articleService.create(new ArticleRequest("Title", "Text", "Author", null));

        ArgumentCaptor<Article> saved = ArgumentCaptor.forClass(Article.class);
        verify(articleRepository).save(saved.capture());
        assertThat(saved.getValue().getPublishedAt()).isEqualTo(NOW_IN_SECONDS);
    }

    @Test
    void updateReplacesAllFields() {
        Article existing = article(1L, "Old title", PUBLISHED_AT);
        when(articleRepository.findById(1L)).thenReturn(Optional.of(existing));

        ArticleResponse result = articleService.update(1L, new ArticleRequest("New title", "New text", "New author", NOW));

        assertThat(result.title()).isEqualTo("New title");
        assertThat(result.content()).isEqualTo("New text");
        assertThat(result.author()).isEqualTo("New author");
        assertThat(result.publishedAt()).isEqualTo(NOW);
        assertThat(existing.getTitle()).isEqualTo("New title");
    }

    @Test
    void updateKeepsStoredPublicationDateWhenItIsMissing() {
        when(articleRepository.findById(1L)).thenReturn(Optional.of(article(1L, "Old title", PUBLISHED_AT)));

        ArticleResponse result = articleService.update(1L, new ArticleRequest("New title", "Text", "Author", null));

        assertThat(result.publishedAt()).isEqualTo(PUBLISHED_AT);
    }

    @Test
    void updateThrowsWhenArticleDoesNotExist() {
        when(articleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.update(99L, new ArticleRequest("Title", "Text", "Author", null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteRemovesExistingArticle() {
        Article existing = article(1L, "Title", PUBLISHED_AT);
        when(articleRepository.findById(1L)).thenReturn(Optional.of(existing));

        articleService.delete(1L);

        verify(articleRepository).delete(existing);
    }

    @Test
    void deleteThrowsWhenArticleDoesNotExist() {
        when(articleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.delete(99L)).isInstanceOf(ResourceNotFoundException.class);
        verify(articleRepository, never()).delete(any());
    }

    private static Article article(Long id, String title, Instant publishedAt) {
        return withId(new Article(title, "Text", "Author", publishedAt), id);
    }

    private static Article withId(Article article, Long id) {
        ReflectionTestUtils.setField(article, "id", id);
        return article;
    }
}
