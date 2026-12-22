package com.mediaportal.service;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages episodes of a particular podcast. An episode is always addressed through its podcast,
 * so an episode of another podcast is reported as not found.
 */
@Service
@Transactional(readOnly = true)
public class EpisodeService {

    private final PodcastRepository podcastRepository;
    private final EpisodeRepository episodeRepository;
    private final EpisodeMapper episodeMapper;

    public EpisodeService(PodcastRepository podcastRepository,
                          EpisodeRepository episodeRepository,
                          EpisodeMapper episodeMapper) {
        this.podcastRepository = podcastRepository;
        this.episodeRepository = episodeRepository;
        this.episodeMapper = episodeMapper;
    }

    public List<EpisodeResponse> findAll(Long podcastId) {
        if (!podcastRepository.existsById(podcastId)) {
            throw podcastNotFound(podcastId);
        }
        return episodeRepository.findAllByPodcastIdOrderByNumberAsc(podcastId).stream()
                .map(episodeMapper::toResponse)
                .toList();
    }

    public EpisodeResponse findById(Long podcastId, Long episodeId) {
        return episodeMapper.toResponse(getEpisode(podcastId, episodeId));
    }

    @Transactional
    public EpisodeResponse create(Long podcastId, EpisodeRequest request) {
        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> podcastNotFound(podcastId));
        ensureNumberIsFree(podcastId, request.number());

        Episode episode = episodeMapper.toEntity(request);
        podcast.addEpisode(episode);
        return episodeMapper.toResponse(episodeRepository.save(episode));
    }

    @Transactional
    public EpisodeResponse update(Long podcastId, Long episodeId, EpisodeRequest request) {
        Episode episode = getEpisode(podcastId, episodeId);
        if (episode.getNumber() != request.number()) {
            ensureNumberIsFree(podcastId, request.number());
        }
        episodeMapper.updateEntity(episode, request);
        return episodeMapper.toResponse(episode);
    }

    /**
     * Removes the episode from its podcast; orphan removal deletes it from the database.
     */
    @Transactional
    public void delete(Long podcastId, Long episodeId) {
        Episode episode = getEpisode(podcastId, episodeId);
        episode.getPodcast().removeEpisode(episode);
    }

    private Episode getEpisode(Long podcastId, Long episodeId) {
        return episodeRepository.findByIdAndPodcastId(episodeId, podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Episode", episodeId));
    }

    private void ensureNumberIsFree(Long podcastId, int number) {
        if (episodeRepository.existsByPodcastIdAndNumber(podcastId, number)) {
            throw new ConflictException(
                    "Podcast with id %d already has an episode with number %d".formatted(podcastId, number));
        }
    }

    private static ResourceNotFoundException podcastNotFound(Long podcastId) {
        return new ResourceNotFoundException("Podcast", podcastId);
    }
}
