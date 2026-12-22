package com.mediaportal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mediaportal.dto.podcast.EpisodeRequest;
import com.mediaportal.dto.podcast.EpisodeResponse;
import com.mediaportal.dto.podcast.PodcastCreateRequest;
import com.mediaportal.dto.podcast.PodcastResponse;
import com.mediaportal.dto.podcast.PodcastUpdateRequest;
import com.mediaportal.entity.Episode;
import com.mediaportal.entity.Podcast;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.EpisodeMapper;
import com.mediaportal.mapper.PodcastMapper;
import com.mediaportal.repository.PodcastRepository;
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
class PodcastServiceTest {

    private static final String AUDIO_URL = "https://cdn.example.com/audio/episode.mp3";

    @Mock
    private PodcastRepository podcastRepository;

    private PodcastService podcastService;

    @BeforeEach
    void setUp() {
        podcastService = new PodcastService(podcastRepository, new PodcastMapper(new EpisodeMapper()));
    }

    @Test
    void findAllReturnsPodcastsWithEpisodes() {
        Podcast first = podcast(1L, "First", episode(10L, 1));
        Podcast second = podcast(2L, "Second");
        when(podcastRepository.findAllWithEpisodes()).thenReturn(List.of(first, second));

        List<PodcastResponse> result = podcastService.findAll();

        assertThat(result).extracting(PodcastResponse::title).containsExactly("First", "Second");
        assertThat(result.getFirst().episodes()).hasSize(1);
        assertThat(result.get(1).episodes()).isEmpty();
    }

    @Test
    void findByIdReturnsEpisodesSortedByNumber() {
        Podcast podcast = podcast(1L, "Tech talks", episode(11L, 2), episode(10L, 1));
        when(podcastRepository.findWithEpisodesById(1L)).thenReturn(Optional.of(podcast));

        PodcastResponse result = podcastService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Tech talks");
        assertThat(result.episodes()).extracting(EpisodeResponse::number).containsExactly(1, 2);
    }

    @Test
    void findByIdThrowsWhenPodcastDoesNotExist() {
        when(podcastRepository.findWithEpisodesById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> podcastService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Podcast with id 99 not found");
    }

    @Test
    void createSavesPodcastWithLinkedEpisodes() {
        when(podcastRepository.save(any(Podcast.class))).thenAnswer(invocation -> invocation.getArgument(0));
        PodcastCreateRequest request = new PodcastCreateRequest("Tech talks", List.of(
                new EpisodeRequest(1, "Pilot", AUDIO_URL, 1800),
                new EpisodeRequest(2, "Second", AUDIO_URL, 2400)));

        PodcastResponse result = podcastService.create(request);

        ArgumentCaptor<Podcast> saved = ArgumentCaptor.forClass(Podcast.class);
        verify(podcastRepository).save(saved.capture());
        Podcast podcast = saved.getValue();
        assertThat(podcast.getTitle()).isEqualTo("Tech talks");
        assertThat(podcast.getEpisodes()).hasSize(2).allSatisfy(episode -> assertThat(episode.getPodcast()).isSameAs(podcast));
        assertThat(result.episodes()).extracting(EpisodeResponse::title).containsExactly("Pilot", "Second");
    }

    @Test
    void createWithoutEpisodesSavesEmptyPodcast() {
        when(podcastRepository.save(any(Podcast.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PodcastResponse result = podcastService.create(new PodcastCreateRequest("Empty", null));

        assertThat(result.title()).isEqualTo("Empty");
        assertThat(result.episodes()).isEmpty();
    }

    @Test
    void updateChangesTitleAndKeepsEpisodes() {
        Podcast podcast = podcast(1L, "Old title", episode(10L, 1));
        when(podcastRepository.findWithEpisodesById(1L)).thenReturn(Optional.of(podcast));

        PodcastResponse result = podcastService.update(1L, new PodcastUpdateRequest("New title"));

        assertThat(result.title()).isEqualTo("New title");
        assertThat(result.episodes()).hasSize(1);
        assertThat(podcast.getTitle()).isEqualTo("New title");
    }

    @Test
    void updateThrowsWhenPodcastDoesNotExist() {
        when(podcastRepository.findWithEpisodesById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> podcastService.update(99L, new PodcastUpdateRequest("Title")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteRemovesExistingPodcast() {
        Podcast podcast = podcast(1L, "Tech talks", episode(10L, 1));
        when(podcastRepository.findWithEpisodesById(1L)).thenReturn(Optional.of(podcast));

        podcastService.delete(1L);

        verify(podcastRepository).delete(podcast);
    }

    @Test
    void deleteThrowsWhenPodcastDoesNotExist() {
        when(podcastRepository.findWithEpisodesById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> podcastService.delete(99L)).isInstanceOf(ResourceNotFoundException.class);
        verify(podcastRepository, never()).delete(any());
    }

    private static Podcast podcast(Long id, String title, Episode... episodes) {
        Podcast podcast = new Podcast(title);
        ReflectionTestUtils.setField(podcast, "id", id);
        for (Episode episode : episodes) {
            podcast.addEpisode(episode);
        }
        return podcast;
    }

    private static Episode episode(Long id, int number) {
        Episode episode = new Episode(number, "Episode " + number, AUDIO_URL, 1800);
        ReflectionTestUtils.setField(episode, "id", id);
        return episode;
    }
}
