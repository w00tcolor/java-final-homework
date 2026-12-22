package com.mediaportal.dto.podcast;

import java.util.List;

public record PodcastResponse(
        Long id,
        String title,
        List<EpisodeResponse> episodes) {
}
