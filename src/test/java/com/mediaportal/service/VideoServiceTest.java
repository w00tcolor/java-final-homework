package com.mediaportal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mediaportal.dto.video.VideoRequest;
import com.mediaportal.dto.video.VideoResponse;
import com.mediaportal.entity.Video;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.VideoMapper;
import com.mediaportal.repository.VideoRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    private static final String URL = "https://cdn.example.com/videos/intro.mp4";

    @Mock
    private VideoRepository videoRepository;

    private VideoService videoService;

    @BeforeEach
    void setUp() {
        videoService = new VideoService(videoRepository, new VideoMapper());
    }

    @Test
    void findAllReturnsAllVideos() {
        when(videoRepository.findAll(VideoService.BY_ID))
                .thenReturn(List.of(video(1L, "First", 60), video(2L, "Second", 120)));

        List<VideoResponse> result = videoService.findAll();

        assertThat(result).extracting(VideoResponse::title).containsExactly("First", "Second");
    }

    @Test
    void findByIdReturnsVideo() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video(1L, "Intro", 90)));

        VideoResponse result = videoService.findById(1L);

        assertThat(result).isEqualTo(new VideoResponse(1L, "Intro", URL, 90));
    }

    @Test
    void findByIdThrowsWhenVideoDoesNotExist() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> videoService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Video with id 99 not found");
    }

    @Test
    void createSavesVideo() {
        when(videoRepository.save(any(Video.class))).thenAnswer(invocation -> withId(invocation.getArgument(0), 1L));

        VideoResponse result = videoService.create(new VideoRequest("Intro", URL, 90));

        assertThat(result).isEqualTo(new VideoResponse(1L, "Intro", URL, 90));
    }

    @Test
    void updateReplacesAllFields() {
        Video existing = video(1L, "Old title", 60);
        when(videoRepository.findById(1L)).thenReturn(Optional.of(existing));
        String newUrl = "https://cdn.example.com/videos/new.mp4";

        VideoResponse result = videoService.update(1L, new VideoRequest("New title", newUrl, 300));

        assertThat(result).isEqualTo(new VideoResponse(1L, "New title", newUrl, 300));
        assertThat(existing.getDurationSeconds()).isEqualTo(300);
    }

    @Test
    void updateThrowsWhenVideoDoesNotExist() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> videoService.update(99L, new VideoRequest("Title", URL, 60)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteRemovesExistingVideo() {
        Video existing = video(1L, "Intro", 90);
        when(videoRepository.findById(1L)).thenReturn(Optional.of(existing));

        videoService.delete(1L);

        verify(videoRepository).delete(existing);
    }

    @Test
    void deleteThrowsWhenVideoDoesNotExist() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> videoService.delete(99L)).isInstanceOf(ResourceNotFoundException.class);
        verify(videoRepository, never()).delete(any());
    }

    private static Video video(Long id, String title, int durationSeconds) {
        return withId(new Video(title, URL, durationSeconds), id);
    }

    private static Video withId(Video video, Long id) {
        ReflectionTestUtils.setField(video, "id", id);
        return video;
    }
}
