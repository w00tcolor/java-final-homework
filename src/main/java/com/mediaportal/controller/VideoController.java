package com.mediaportal.controller;

import static com.mediaportal.config.OpenApiConfig.BAD_REQUEST;
import static com.mediaportal.config.OpenApiConfig.NOT_FOUND;

import com.mediaportal.dto.video.VideoRequest;
import com.mediaportal.dto.video.VideoResponse;
import com.mediaportal.service.VideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/videos")
@Tag(name = "Видео", description = "Управление видео")
public class VideoController {

    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    @GetMapping
    @Operation(summary = "Список видео")
    @ApiResponse(responseCode = "200", description = "Список видео")
    public List<VideoResponse> getAll() {
        return videoService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить видео")
    @ApiResponse(responseCode = "200", description = "Видео найдено")
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public VideoResponse getById(@PathVariable Long id) {
        return videoService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Создать видео")
    @ApiResponse(responseCode = "201", description = "Видео создано, его адрес — в заголовке Location")
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    public ResponseEntity<VideoResponse> create(@Valid @RequestBody VideoRequest request) {
        VideoResponse created = videoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить видео", description = "Заменяет все поля видео.")
    @ApiResponse(responseCode = "200", description = "Видео обновлено")
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public VideoResponse update(@PathVariable Long id, @Valid @RequestBody VideoRequest request) {
        return videoService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить видео")
    @ApiResponse(responseCode = "204", description = "Видео удалено")
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public void delete(@PathVariable Long id) {
        videoService.delete(id);
    }
}
