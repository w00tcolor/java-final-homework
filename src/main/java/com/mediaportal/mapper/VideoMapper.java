package com.mediaportal.mapper;

import com.mediaportal.dto.video.VideoRequest;
import com.mediaportal.dto.video.VideoResponse;
import com.mediaportal.entity.Video;
import org.springframework.stereotype.Component;

@Component
public class VideoMapper {

    public Video toEntity(VideoRequest request) {
        return new Video(request.title(), request.url(), request.durationSeconds());
    }

    public void updateEntity(Video video, VideoRequest request) {
        video.setTitle(request.title());
        video.setUrl(request.url());
        video.setDurationSeconds(request.durationSeconds());
    }

    public VideoResponse toResponse(Video video) {
        return new VideoResponse(video.getId(), video.getTitle(), video.getUrl(), video.getDurationSeconds());
    }
}
