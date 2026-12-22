package com.mediaportal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mediaportal.dto.podcast.EpisodeRequest;
import com.mediaportal.dto.podcast.EpisodeResponse;
import com.mediaportal.entity.Episode;
import com.mediaportal.entity.Podcast;
import com.mediaportal.exception.ConflictException;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.EpisodeMapper;
import com.mediaportal.repository.EpisodeRepository;
import com.mediaportal.repository.PodcastRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class EpisodeServiceTest {

    private static final Long PODCAST_ID = 1L;
    private static final String AUDIO_URL = "https://cdn.example.com/audio/episode.mp3";

    @Mock
    private PodcastRepository podcastRepository;

    @Mock
    private EpisodeRepository episodeRepository;

    private EpisodeService episodeService;
    private Podcast podcast;

    @BeforeEach
    void setUp() {
        episodeService = new EpisodeService(podcastRepository, episodeRepository, new EpisodeMapper());
        podcast = new Podcast("Tech talks");
        ReflectionTestUtils.setField(podcast, "id", PODCAST_ID);
    }

    @Test
    void findAllReturnsEpisodesOfPodcast() {
        when(podcastRepository.existsById(PODCAST_ID)).thenReturn(true);
        when(episodeRepository.findAllByPodcastIdOrderByNumberAsc(PODCAST_ID))
                .thenReturn(List.of(episode(10L, 1), episode(11L, 2)));

        List<EpisodeResponse> result = episodeService.findAll(PODCAST_ID);

        assertThat(result).extracting(EpisodeResponse::number).containsExactly(1, 2);
    }

    @Test
    void findAllThrowsWhenPodcastDoesNotExist() {
        when(podcastRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> episodeService.findAll(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Podcast with id 99 not found");
        verify(episodeRepository, never()).findAllByPodcastIdOrderByNumberAsc(anyLong());
    }

    @Test
    void findByIdReturnsEpisode() {
        when(episodeRepository.findByIdAndPodcastId(10L, PODCAST_ID)).thenReturn(Optional.of(episode(10L, 1)));

        EpisodeResponse result = episodeService.findById(PODCAST_ID, 10L);

        assertThat(result).isEqualTo(new EpisodeResponse(10L, 1, "Episode 1", AUDIO_URL, 1800));
    }

    @Test
    void findByIdThrowsWhenEpisodeDoesNotBelongToPodcast() {
        when(episodeRepository.findByIdAndPodcastId(10L, PODCAST_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> episodeService.findById(PODCAST_ID, 10L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Episode with id 10 not found");
    }

    @Test
    void createAddsEpisodeToPodcast() {
        when(podcastRepository.findById(PODCAST_ID)).thenReturn(Optional.of(podcast));
        when(episodeRepository.existsByPodcastIdAndNumber(PODCAST_ID, 1)).thenReturn(false);
        when(episodeRepository.save(any(Episode.class))).thenAnswer(invocation -> withId(invocation.getArgument(0), 10L));

        EpisodeResponse result = episodeService.create(PODCAST_ID, new EpisodeRequest(1, "Pilot", AUDIO_URL, 1800));

        assertThat(result).isEqualTo(new EpisodeResponse(10L, 1, "Pilot", AUDIO_URL, 1800));
        assertThat(podcast.getEpisodes()).singleElement()
                .satisfies(episode -> assertThat(episode.getPodcast()).isSameAs(podcast));
    }

    @Test
    void createThrowsWhenPodcastDoesNotExist() {
        when(podcastRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> episodeService.create(99L, new EpisodeRequest(1, "Pilot", AUDIO_URL, 1800)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(episodeRepository, never()).save(any());
    }

    @Test
    void createThrowsWhenNumberIsAlreadyUsed() {
        when(podcastRepository.findById(PODCAST_ID)).thenReturn(Optional.of(podcast));
        when(episodeRepository.existsByPodcastIdAndNumber(PODCAST_ID, 1)).thenReturn(true);

        assertThatThrownBy(() -> episodeService.create(PODCAST_ID, new EpisodeRequest(1, "Pilot", AUDIO_URL, 1800)))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Podcast with id 1 already has an episode with number 1");
        verify(episodeRepository, never()).save(any());
    }

    @Test
    void updateWithSameNumberDoesNotCheckForConflicts() {
        Episode episode = episode(10L, 1);
        when(episodeRepository.findByIdAndPodcastId(10L, PODCAST_ID)).thenReturn(Optional.of(episode));

        EpisodeResponse result = episodeService.update(PODCAST_ID, 10L, new EpisodeRequest(1, "Renamed", AUDIO_URL, 2000));

        assertThat(result.title()).isEqualTo("Renamed");
        assertThat(result.durationSeconds()).isEqualTo(2000);
        verify(episodeRepository, never()).existsByPodcastIdAndNumber(anyLong(), anyInt());
    }

    @Test
    void updateChangesNumberWhenItIsFree() {
        Episode episode = episode(10L, 1);
        when(episodeRepository.findByIdAndPodcastId(10L, PODCAST_ID)).thenReturn(Optional.of(episode));
        when(episodeRepository.existsByPodcastIdAndNumber(PODCAST_ID, 5)).thenReturn(false);

        EpisodeResponse result = episodeService.update(PODCAST_ID, 10L, new EpisodeRequest(5, "Moved", AUDIO_URL, 1800));

        assertThat(result.number()).isEqualTo(5);
        assertThat(episode.getNumber()).isEqualTo(5);
    }

    @Test
    void updateThrowsWhenNewNumberIsAlreadyUsed() {
        Episode episode = episode(10L, 1);
        when(episodeRepository.findByIdAndPodcastId(10L, PODCAST_ID)).thenReturn(Optional.of(episode));
        when(episodeRepository.existsByPodcastIdAndNumber(PODCAST_ID, 2)).thenReturn(true);

        assertThatThrownBy(() -> episodeService.update(PODCAST_ID, 10L, new EpisodeRequest(2, "Moved", AUDIO_URL, 1800)))
                .isInstanceOf(ConflictException.class);
        assertThat(episode.getNumber()).isEqualTo(1);
        assertThat(episode.getTitle()).isEqualTo("Episode 1");
    }

    @Test
    void updateThrowsWhenEpisodeDoesNotExist() {
        when(episodeRepository.findByIdAndPodcastId(99L, PODCAST_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> episodeService.update(PODCAST_ID, 99L, new EpisodeRequest(1, "Title", AUDIO_URL, 60)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteRemovesEpisodeFromPodcast() {
        Episode episode = episode(10L, 1);
        when(episodeRepository.findByIdAndPodcastId(10L, PODCAST_ID)).thenReturn(Optional.of(episode));

        episodeService.delete(PODCAST_ID, 10L);

        assertThat(podcast.getEpisodes()).isEmpty();
        assertThat(episode.getPodcast()).isNull();
    }

    @Test
    void deleteThrowsWhenEpisodeDoesNotExist() {
        when(episodeRepository.findByIdAndPodcastId(99L, PODCAST_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> episodeService.delete(PODCAST_ID, 99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    private Episode episode(Long id, int number) {
        Episode episode = withId(new Episode(number, "Episode " + number, AUDIO_URL, 1800), id);
        podcast.addEpisode(episode);
        return episode;
    }

    private static Episode withId(Episode episode, Long id) {
        ReflectionTestUtils.setField(episode, "id", id);
        return episode;
    }
}
