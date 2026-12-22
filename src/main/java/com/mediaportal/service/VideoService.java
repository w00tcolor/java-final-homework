package com.mediaportal.service;

import com.mediaportal.dto.video.VideoRequest;
import com.mediaportal.dto.video.VideoResponse;
import com.mediaportal.entity.Video;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.VideoMapper;
import com.mediaportal.repository.VideoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class VideoService {

    static final Sort BY_ID = Sort.by("id");

    private final VideoRepository videoRepository;
    private final VideoMapper videoMapper;

    public VideoService(VideoRepository videoRepository, VideoMapper videoMapper) {
        this.videoRepository = videoRepository;
        this.videoMapper = videoMapper;
    }

    public List<VideoResponse> findAll() {
        return videoRepository.findAll(BY_ID).stream()
                .map(videoMapper::toResponse)
                .toList();
    }

    public VideoResponse findById(Long id) {
        return videoMapper.toResponse(getVideo(id));
    }

    @Transactional
    public VideoResponse create(VideoRequest request) {
        Video saved = videoRepository.save(videoMapper.toEntity(request));
        return videoMapper.toResponse(saved);
    }

    @Transactional
    public VideoResponse update(Long id, VideoRequest request) {
        Video video = getVideo(id);
        videoMapper.updateEntity(video, request);
        return videoMapper.toResponse(video);
    }

    @Transactional
    public void delete(Long id) {
        videoRepository.delete(getVideo(id));
    }

    private Video getVideo(Long id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video", id));
    }
}
