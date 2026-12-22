package com.mediaportal.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItems;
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

import com.mediaportal.entity.Episode;
import com.mediaportal.entity.Podcast;
import com.mediaportal.repository.EpisodeRepository;
import com.mediaportal.repository.PodcastRepository;
import com.mediaportal.support.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

class PodcastApiIntegrationTest extends AbstractIntegrationTest {

    private static final String PODCASTS = "/api/podcasts";
    private static final String AUDIO_URL = "https://cdn.example.com/audio/episode.mp3";

    @Autowired
    private PodcastRepository podcastRepository;

    @Autowired
    private EpisodeRepository episodeRepository;

    @BeforeEach
    void cleanDatabase() {
        podcastRepository.deleteAll();
    }

    @Test
    void createWithEpisodesReturns201AndEpisodesSortedByNumber() throws Exception {
        String body = """
                {
                  "title": "Tech talks",
                  "episodes": [
                    {"number": 2, "title": "Second", "audioUrl": "%1$s", "durationSeconds": 2400},
                    {"number": 1, "title": "Pilot", "audioUrl": "%1$s", "durationSeconds": 1800}
                  ]
                }
                """.formatted(AUDIO_URL);

        mockMvc.perform(post(PODCASTS).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/podcasts/\\d+")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title").value("Tech talks"))
                .andExpect(jsonPath("$.episodes", hasSize(2)))
                .andExpect(jsonPath("$.episodes[0].id", notNullValue()))
                .andExpect(jsonPath("$.episodes[0].number").value(1))
                .andExpect(jsonPath("$.episodes[0].title").value("Pilot"))
                .andExpect(jsonPath("$.episodes[1].number").value(2));

        assertThat(podcastRepository.count()).isEqualTo(1);
        assertThat(episodeRepository.count()).isEqualTo(2);
    }

    @Test
    void createWithoutEpisodesReturnsEmptyList() throws Exception {
        mockMvc.perform(post(PODCASTS).contentType(MediaType.APPLICATION_JSON).content("{\"title\": \"New show\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.episodes", hasSize(0)));
    }

    @Test
    void createWithInvalidPodcastAndEpisodeReturns400() throws Exception {
        String body = """
                {
                  "title": "",
                  "episodes": [
                    {"number": 1, "title": "Pilot", "audioUrl": "not a url", "durationSeconds": 1800},
                    {"title": "No number", "audioUrl": "%s", "durationSeconds": 1800}
                  ]
                }
                """.formatted(AUDIO_URL);

        mockMvc.perform(post(PODCASTS).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItems("title", "episodes[0].audioUrl", "episodes[1].number")));

        assertThat(podcastRepository.count()).isZero();
    }

    @Test
    void createWithDuplicateEpisodeNumbersReturns400() throws Exception {
        String body = """
                {
                  "title": "Tech talks",
                  "episodes": [
                    {"number": 1, "title": "Pilot", "audioUrl": "%1$s", "durationSeconds": 1800},
                    {"number": 1, "title": "Copy", "audioUrl": "%1$s", "durationSeconds": 1800}
                  ]
                }
                """.formatted(AUDIO_URL);

        mockMvc.perform(post(PODCASTS).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors", hasSize(1)))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("episodes"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("episode numbers must be unique"));

        assertThat(podcastRepository.count()).isZero();
    }

    @Test
    void getAllReturnsPodcastsWithEpisodes() throws Exception {
        savePodcast("First", new Episode(1, "Pilot", AUDIO_URL, 1800));
        savePodcast("Second");

        mockMvc.perform(get(PODCASTS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("First"))
                .andExpect(jsonPath("$[0].episodes", hasSize(1)))
                .andExpect(jsonPath("$[1].title").value("Second"))
                .andExpect(jsonPath("$[1].episodes", hasSize(0)));
    }

    @Test
    void getByIdReturnsPodcastWithEpisodes() throws Exception {
        Podcast podcast = savePodcast("Tech talks",
                new Episode(2, "Second", AUDIO_URL, 2400),
                new Episode(1, "Pilot", AUDIO_URL, 1800));

        mockMvc.perform(get(PODCASTS + "/{id}", podcast.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Tech talks"))
                .andExpect(jsonPath("$.episodes[0].number").value(1))
                .andExpect(jsonPath("$.episodes[0].audioUrl").value(AUDIO_URL))
                .andExpect(jsonPath("$.episodes[0].durationSeconds").value(1800))
                .andExpect(jsonPath("$.episodes[1].number").value(2));
    }

    @Test
    void getByIdReturns404WhenPodcastDoesNotExist() throws Exception {
        mockMvc.perform(get(PODCASTS + "/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Podcast with id 999 not found"));
    }

    @Test
    void updateChangesTitleAndKeepsEpisodes() throws Exception {
        Podcast podcast = savePodcast("Old title", new Episode(1, "Pilot", AUDIO_URL, 1800));

        mockMvc.perform(put(PODCASTS + "/{id}", podcast.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"New title\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New title"))
                .andExpect(jsonPath("$.episodes", hasSize(1)));

        assertThat(podcastRepository.findById(podcast.getId()).orElseThrow().getTitle()).isEqualTo("New title");
    }

    @Test
    void updateReturns404WhenPodcastDoesNotExist() throws Exception {
        mockMvc.perform(put(PODCASTS + "/{id}", 999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Title\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateWithBlankTitleReturns400() throws Exception {
        Podcast podcast = savePodcast("Title");

        mockMvc.perform(put(PODCASTS + "/{id}", podcast.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("title"));
    }

    @Test
    void deleteRemovesPodcastWithEpisodes() throws Exception {
        Podcast podcast = savePodcast("Tech talks",
                new Episode(1, "Pilot", AUDIO_URL, 1800),
                new Episode(2, "Second", AUDIO_URL, 2400));

        mockMvc.perform(delete(PODCASTS + "/{id}", podcast.getId()))
                .andExpect(status().isNoContent());

        assertThat(podcastRepository.existsById(podcast.getId())).isFalse();
        assertThat(episodeRepository.count()).isZero();
    }

    @Test
    void deleteReturns404WhenPodcastDoesNotExist() throws Exception {
        mockMvc.perform(delete(PODCASTS + "/{id}", 999))
                .andExpect(status().isNotFound());
    }

    private Podcast savePodcast(String title, Episode... episodes) {
        Podcast podcast = new Podcast(title);
        for (Episode episode : episodes) {
            podcast.addEpisode(episode);
        }
        return podcastRepository.save(podcast);
    }
}
