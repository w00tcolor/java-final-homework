package com.mediaportal.dto.podcast;

public record EpisodeResponse(
        Long id,
        int number,
        String title,
        String audioUrl,
        int durationSeconds) {
}
