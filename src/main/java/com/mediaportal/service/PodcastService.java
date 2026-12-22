package com.mediaportal.service;

import com.mediaportal.dto.podcast.PodcastCreateRequest;
import com.mediaportal.dto.podcast.PodcastResponse;
import com.mediaportal.dto.podcast.PodcastUpdateRequest;
import com.mediaportal.entity.Podcast;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.PodcastMapper;
import com.mediaportal.repository.PodcastRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PodcastService {

    private final PodcastRepository podcastRepository;
    private final PodcastMapper podcastMapper;

    public PodcastService(PodcastRepository podcastRepository, PodcastMapper podcastMapper) {
        this.podcastRepository = podcastRepository;
        this.podcastMapper = podcastMapper;
    }

    public List<PodcastResponse> findAll() {
        return podcastRepository.findAllWithEpisodes().stream()
                .map(podcastMapper::toResponse)
                .toList();
    }

    public PodcastResponse findById(Long id) {
        return podcastMapper.toResponse(getPodcast(id));
    }

    /**
     * Creates a podcast together with the episodes from the request; episodes are saved by cascade.
     */
    @Transactional
    public PodcastResponse create(PodcastCreateRequest request) {
        Podcast saved = podcastRepository.save(podcastMapper.toEntity(request));
        return podcastMapper.toResponse(saved);
    }

    @Transactional
    public PodcastResponse update(Long id, PodcastUpdateRequest request) {
        Podcast podcast = getPodcast(id);
        podcast.setTitle(request.title());
        return podcastMapper.toResponse(podcast);
    }

    /**
     * Deletes a podcast with all its episodes.
     */
    @Transactional
    public void delete(Long id) {
        podcastRepository.delete(getPodcast(id));
    }

    private Podcast getPodcast(Long id) {
        return podcastRepository.findWithEpisodesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast", id));
    }
}
