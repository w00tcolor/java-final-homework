package com.mediaportal.mapper;

import com.mediaportal.dto.podcast.EpisodeRequest;
import com.mediaportal.dto.podcast.EpisodeResponse;
import com.mediaportal.entity.Episode;
import org.springframework.stereotype.Component;

@Component
public class EpisodeMapper {

    public Episode toEntity(EpisodeRequest request) {
        return new Episode(request.number(), request.title(), request.audioUrl(), request.durationSeconds());
    }

    public void updateEntity(Episode episode, EpisodeRequest request) {
        episode.setNumber(request.number());
        episode.setTitle(request.title());
        episode.setAudioUrl(request.audioUrl());
        episode.setDurationSeconds(request.durationSeconds());
    }

    public EpisodeResponse toResponse(Episode episode) {
        return new EpisodeResponse(
                episode.getId(),
                episode.getNumber(),
                episode.getTitle(),
                episode.getAudioUrl(),
                episode.getDurationSeconds());
    }
}
