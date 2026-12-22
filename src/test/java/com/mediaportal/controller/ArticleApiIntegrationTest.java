package com.mediaportal.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mediaportal.entity.Article;
import com.mediaportal.repository.ArticleRepository;
import com.mediaportal.support.AbstractIntegrationTest;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

class ArticleApiIntegrationTest extends AbstractIntegrationTest {

    private static final String ARTICLES = "/api/articles";

    @Autowired
    private ArticleRepository articleRepository;

    @BeforeEach
    void cleanDatabase() {
        articleRepository.deleteAll();
    }

    @Test
    void createReturns201WithLocationAndStoresArticle() throws Exception {
        String body = """
                {
                  "title": "Spring Boot 4",
                  "content": "What is new in the release",
                  "author": "Jane Doe",
                  "publishedAt": "2026-12-01T10:00:00Z"
                }
                """;

        mockMvc.perform(post(ARTICLES).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/articles/\\d+")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title").value("Spring Boot 4"))
                .andExpect(jsonPath("$.content").value("What is new in the release"))
                .andExpect(jsonPath("$.author").value("Jane Doe"))
                .andExpect(jsonPath("$.publishedAt").value("2026-12-01T10:00:00Z"));

        assertThat(articleRepository.findAll())
                .singleElement()
                .satisfies(stored -> assertThat(stored.getTitle()).isEqualTo("Spring Boot 4"));
    }

    @Test
    void createWithoutPublicationDatePublishesNow() throws Exception {
        String body = """
                {"title": "Breaking news", "content": "Text", "author": "John Smith"}
                """;

        mockMvc.perform(post(ARTICLES).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.publishedAt", notNullValue()));
    }

    @Test
    void createWithInvalidDataReturns400WithFieldErrors() throws Exception {
        String body = """
                {"title": "  ", "author": "John Smith"}
                """;

        mockMvc.perform(post(ARTICLES).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value(ARTICLES))
                .andExpect(jsonPath("$.fieldErrors", hasSize(2)))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("content"))
                .andExpect(jsonPath("$.fieldErrors[1].field").value("title"));

        assertThat(articleRepository.count()).isZero();
    }

    @Test
    void createWithMalformedJsonReturns400() throws Exception {
        mockMvc.perform(post(ARTICLES).contentType(MediaType.APPLICATION_JSON).content("{\"title\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or malformed"));
    }

    @Test
    void getAllReturnsArticlesNewestFirst() throws Exception {
        saveArticle("Older", Instant.parse("2026-11-01T00:00:00Z"));
        saveArticle("Newer", Instant.parse("2026-12-01T00:00:00Z"));

        mockMvc.perform(get(ARTICLES))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Newer"))
                .andExpect(jsonPath("$[1].title").value("Older"));
    }

    @Test
    void getByIdReturnsArticle() throws Exception {
        Article article = saveArticle("Title", Instant.parse("2026-12-01T10:00:00Z"));

        mockMvc.perform(get(ARTICLES + "/{id}", article.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(article.getId()))
                .andExpect(jsonPath("$.title").value("Title"))
                .andExpect(jsonPath("$.publishedAt").value("2026-12-01T10:00:00Z"));
    }

    @Test
    void getByIdReturns404WhenArticleDoesNotExist() throws Exception {
        mockMvc.perform(get(ARTICLES + "/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Article with id 999 not found"))
                .andExpect(jsonPath("$.fieldErrors", hasSize(0)));
    }

    @Test
    void getByIdReturns400WhenIdIsNotANumber() throws Exception {
        mockMvc.perform(get(ARTICLES + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Parameter 'id' has invalid value 'abc'"));
    }

    @Test
    void updateReplacesArticle() throws Exception {
        Article article = saveArticle("Old title", Instant.parse("2026-11-01T00:00:00Z"));
        String body = """
                {"title": "New title", "content": "New text", "author": "New author"}
                """;

        mockMvc.perform(put(ARTICLES + "/{id}", article.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New title"))
                .andExpect(jsonPath("$.content").value("New text"))
                .andExpect(jsonPath("$.author").value("New author"))
                .andExpect(jsonPath("$.publishedAt").value("2026-11-01T00:00:00Z"));

        Article stored = articleRepository.findById(article.getId()).orElseThrow();
        assertThat(stored.getTitle()).isEqualTo("New title");
    }

    @Test
    void updateReturns404WhenArticleDoesNotExist() throws Exception {
        String body = """
                {"title": "Title", "content": "Text", "author": "Author"}
                """;

        mockMvc.perform(put(ARTICLES + "/{id}", 999).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateWithInvalidDataReturns400() throws Exception {
        Article article = saveArticle("Title", Instant.parse("2026-11-01T00:00:00Z"));
        String body = """
                {"title": "Title", "content": "Text", "author": ""}
                """;

        mockMvc.perform(put(ARTICLES + "/{id}", article.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("author"));
    }

    @Test
    void deleteReturns204AndRemovesArticle() throws Exception {
        Article article = saveArticle("Title", Instant.parse("2026-11-01T00:00:00Z"));

        mockMvc.perform(delete(ARTICLES + "/{id}", article.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(ARTICLES + "/{id}", article.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns404WhenArticleDoesNotExist() throws Exception {
        mockMvc.perform(delete(ARTICLES + "/{id}", 999))
                .andExpect(status().isNotFound());
    }

    private Article saveArticle(String title, Instant publishedAt) {
        return articleRepository.save(new Article(title, "Text", "Author", publishedAt));
    }
}
