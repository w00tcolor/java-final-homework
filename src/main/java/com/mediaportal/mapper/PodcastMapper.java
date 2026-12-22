package com.mediaportal.mapper;

import com.mediaportal.dto.podcast.EpisodeResponse;
import com.mediaportal.dto.podcast.PodcastCreateRequest;
import com.mediaportal.dto.podcast.PodcastResponse;
import com.mediaportal.entity.Episode;
import com.mediaportal.entity.Podcast;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PodcastMapper {

    private static final Comparator<Episode> BY_NUMBER = Comparator.comparingInt(Episode::getNumber);

    private final EpisodeMapper episodeMapper;

    public PodcastMapper(EpisodeMapper episodeMapper) {
        this.episodeMapper = episodeMapper;
    }

    public Podcast toEntity(PodcastCreateRequest request) {
        Podcast podcast = new Podcast(request.title());
        request.episodes().forEach(episode -> podcast.addEpisode(episodeMapper.toEntity(episode)));
        return podcast;
    }

    public PodcastResponse toResponse(Podcast podcast) {
        List<EpisodeResponse> episodes = podcast.getEpisodes().stream()
                .sorted(BY_NUMBER)
                .map(episodeMapper::toResponse)
                .toList();
        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodes);
    }
}
