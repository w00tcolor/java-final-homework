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

import com.mediaportal.entity.Episode;
import com.mediaportal.entity.Podcast;
import com.mediaportal.repository.EpisodeRepository;
import com.mediaportal.repository.PodcastRepository;
import com.mediaportal.support.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

class EpisodeApiIntegrationTest extends AbstractIntegrationTest {

    private static final String EPISODES = "/api/podcasts/{podcastId}/episodes";
    private static final String EPISODE = EPISODES + "/{episodeId}";
    private static final String AUDIO_URL = "https://cdn.example.com/audio/episode.mp3";

    @Autowired
    private PodcastRepository podcastRepository;

    @Autowired
    private EpisodeRepository episodeRepository;

    private Podcast podcast;

    @BeforeEach
    void setUp() {
        podcastRepository.deleteAll();
        podcast = new Podcast("Tech talks");
        podcast.addEpisode(new Episode(2, "Second", AUDIO_URL, 2400));
        podcast.addEpisode(new Episode(1, "Pilot", AUDIO_URL, 1800));
        podcast = podcastRepository.save(podcast);
    }

    @Test
    void getAllReturnsEpisodesSortedByNumber() throws Exception {
        mockMvc.perform(get(EPISODES, podcast.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].number").value(1))
                .andExpect(jsonPath("$[1].number").value(2));
    }

    @Test
    void getAllReturns404WhenPodcastDoesNotExist() throws Exception {
        mockMvc.perform(get(EPISODES, 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Podcast with id 999 not found"));
    }

    @Test
    void getByIdReturnsEpisode() throws Exception {
        Episode pilot = episodeWithNumber(1);

        mockMvc.perform(get(EPISODE, podcast.getId(), pilot.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(pilot.getId()))
                .andExpect(jsonPath("$.title").value("Pilot"))
                .andExpect(jsonPath("$.audioUrl").value(AUDIO_URL))
                .andExpect(jsonPath("$.durationSeconds").value(1800));
    }

    @Test
    void getByIdReturns404ForEpisodeOfAnotherPodcast() throws Exception {
        Podcast other = podcastRepository.save(new Podcast("Other show"));
        Episode pilot = episodeWithNumber(1);

        mockMvc.perform(get(EPISODE, other.getId(), pilot.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Episode with id %d not found".formatted(pilot.getId())));
    }

    @Test
    void createReturns201WithLocation() throws Exception {
        String body = """
                {"number": 3, "title": "Third", "audioUrl": "%s", "durationSeconds": 3000}
                """.formatted(AUDIO_URL);

        mockMvc.perform(post(EPISODES, podcast.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/podcasts/\\d+/episodes/\\d+")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.number").value(3))
                .andExpect(jsonPath("$.title").value("Third"));

        assertThat(episodeRepository.findAllByPodcastIdOrderByNumberAsc(podcast.getId())).hasSize(3);
    }

    @Test
    void createReturns409WhenNumberIsAlreadyUsed() throws Exception {
        String body = """
                {"number": 1, "title": "Duplicate", "audioUrl": "%s", "durationSeconds": 1800}
                """.formatted(AUDIO_URL);

        mockMvc.perform(post(EPISODES, podcast.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Podcast with id %d already has an episode with number 1".formatted(podcast.getId())));

        assertThat(episodeRepository.count()).isEqualTo(2);
    }

    @Test
    void createWithInvalidDataReturns400() throws Exception {
        String body = """
                {"number": 0, "title": "Third", "audioUrl": "%s", "durationSeconds": 3000}
                """.formatted(AUDIO_URL);

        mockMvc.perform(post(EPISODES, podcast.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("number"));
    }

    @Test
    void createReturns404WhenPodcastDoesNotExist() throws Exception {
        String body = """
                {"number": 1, "title": "Pilot", "audioUrl": "%s", "durationSeconds": 1800}
                """.formatted(AUDIO_URL);

        mockMvc.perform(post(EPISODES, 999).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateReplacesEpisode() throws Exception {
        Episode pilot = episodeWithNumber(1);
        String body = """
                {"number": 5, "title": "Pilot (remastered)", "audioUrl": "%s", "durationSeconds": 1900}
                """.formatted(AUDIO_URL);

        mockMvc.perform(put(EPISODE, podcast.getId(), pilot.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(5))
                .andExpect(jsonPath("$.title").value("Pilot (remastered)"))
                .andExpect(jsonPath("$.durationSeconds").value(1900));

        Episode stored = episodeRepository.findById(pilot.getId()).orElseThrow();
        assertThat(stored.getNumber()).isEqualTo(5);
    }

    @Test
    void updateReturns409WhenNewNumberIsAlreadyUsed() throws Exception {
        Episode pilot = episodeWithNumber(1);
        String body = """
                {"number": 2, "title": "Pilot", "audioUrl": "%s", "durationSeconds": 1800}
                """.formatted(AUDIO_URL);

        mockMvc.perform(put(EPISODE, podcast.getId(), pilot.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void updateReturns404WhenEpisodeDoesNotExist() throws Exception {
        String body = """
                {"number": 7, "title": "Missing", "audioUrl": "%s", "durationSeconds": 1800}
                """.formatted(AUDIO_URL);

        mockMvc.perform(put(EPISODE, podcast.getId(), 999).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteRemovesOnlyThatEpisode() throws Exception {
        Episode pilot = episodeWithNumber(1);

        mockMvc.perform(delete(EPISODE, podcast.getId(), pilot.getId()))
                .andExpect(status().isNoContent());

        assertThat(episodeRepository.existsById(pilot.getId())).isFalse();
        assertThat(episodeRepository.findAllByPodcastIdOrderByNumberAsc(podcast.getId()))
                .extracting(Episode::getNumber)
                .containsExactly(2);
    }

    @Test
    void deleteReturns404WhenEpisodeDoesNotExist() throws Exception {
        mockMvc.perform(delete(EPISODE, podcast.getId(), 999))
                .andExpect(status().isNotFound());
    }

    private Episode episodeWithNumber(int number) {
        return podcast.getEpisodes().stream()
                .filter(episode -> episode.getNumber() == number)
                .findFirst()
                .orElseThrow();
    }
}
