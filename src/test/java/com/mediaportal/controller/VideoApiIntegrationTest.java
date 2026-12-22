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

import com.mediaportal.entity.Video;
import com.mediaportal.repository.VideoRepository;
import com.mediaportal.support.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

class VideoApiIntegrationTest extends AbstractIntegrationTest {

    private static final String VIDEOS = "/api/videos";
    private static final String URL = "https://cdn.example.com/videos/intro.mp4";

    @Autowired
    private VideoRepository videoRepository;

    @BeforeEach
    void cleanDatabase() {
        videoRepository.deleteAll();
    }

    @Test
    void createReturns201WithLocationAndStoresVideo() throws Exception {
        String body = """
                {"title": "Intro", "url": "%s", "durationSeconds": 95}
                """.formatted(URL);

        mockMvc.perform(post(VIDEOS).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/videos/\\d+")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title").value("Intro"))
                .andExpect(jsonPath("$.url").value(URL))
                .andExpect(jsonPath("$.durationSeconds").value(95));

        assertThat(videoRepository.findAll())
                .singleElement()
                .satisfies(stored -> assertThat(stored.getUrl()).isEqualTo(URL));
    }

    @Test
    void createWithInvalidDataReturns400WithFieldErrors() throws Exception {
        String body = """
                {"title": "", "url": "not a url", "durationSeconds": 0}
                """;

        mockMvc.perform(post(VIDEOS).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors", hasSize(3)))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("durationSeconds"))
                .andExpect(jsonPath("$.fieldErrors[1].field").value("title"))
                .andExpect(jsonPath("$.fieldErrors[2].field").value("url"));

        assertThat(videoRepository.count()).isZero();
    }

    @Test
    void createWithoutDurationReturns400() throws Exception {
        String body = """
                {"title": "Intro", "url": "%s"}
                """.formatted(URL);

        mockMvc.perform(post(VIDEOS).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("durationSeconds"));
    }

    @Test
    void getAllReturnsVideos() throws Exception {
        saveVideo("First", 60);
        saveVideo("Second", 120);

        mockMvc.perform(get(VIDEOS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("First"))
                .andExpect(jsonPath("$[1].title").value("Second"));
    }

    @Test
    void getByIdReturnsVideo() throws Exception {
        Video video = saveVideo("Intro", 95);

        mockMvc.perform(get(VIDEOS + "/{id}", video.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(video.getId()))
                .andExpect(jsonPath("$.durationSeconds").value(95));
    }

    @Test
    void getByIdReturns404WhenVideoDoesNotExist() throws Exception {
        mockMvc.perform(get(VIDEOS + "/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Video with id 999 not found"));
    }

    @Test
    void updateReplacesVideo() throws Exception {
        Video video = saveVideo("Old title", 60);
        String newUrl = "https://cdn.example.com/videos/updated.mp4";
        String body = """
                {"title": "New title", "url": "%s", "durationSeconds": 300}
                """.formatted(newUrl);

        mockMvc.perform(put(VIDEOS + "/{id}", video.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New title"))
                .andExpect(jsonPath("$.url").value(newUrl))
                .andExpect(jsonPath("$.durationSeconds").value(300));

        Video stored = videoRepository.findById(video.getId()).orElseThrow();
        assertThat(stored.getTitle()).isEqualTo("New title");
        assertThat(stored.getDurationSeconds()).isEqualTo(300);
    }

    @Test
    void updateReturns404WhenVideoDoesNotExist() throws Exception {
        String body = """
                {"title": "Title", "url": "%s", "durationSeconds": 60}
                """.formatted(URL);

        mockMvc.perform(put(VIDEOS + "/{id}", 999).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateWithInvalidDataReturns400() throws Exception {
        Video video = saveVideo("Title", 60);
        String body = """
                {"title": "Title", "url": "%s", "durationSeconds": -5}
                """.formatted(URL);

        mockMvc.perform(put(VIDEOS + "/{id}", video.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("durationSeconds"));
    }

    @Test
    void deleteReturns204AndRemovesVideo() throws Exception {
        Video video = saveVideo("Intro", 60);

        mockMvc.perform(delete(VIDEOS + "/{id}", video.getId()))
                .andExpect(status().isNoContent());

        assertThat(videoRepository.existsById(video.getId())).isFalse();
    }

    @Test
    void deleteReturns404WhenVideoDoesNotExist() throws Exception {
        mockMvc.perform(delete(VIDEOS + "/{id}", 999))
                .andExpect(status().isNotFound());
    }

    private Video saveVideo(String title, int durationSeconds) {
        return videoRepository.save(new Video(title, URL, durationSeconds));
    }
}
