package com.mediaportal.dto.video;

public record VideoResponse(
        Long id,
        String title,
        String url,
        int durationSeconds) {
}
