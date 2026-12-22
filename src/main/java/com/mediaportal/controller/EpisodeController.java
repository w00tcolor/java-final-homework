package com.mediaportal.controller;

import com.mediaportal.dto.podcast.EpisodeRequest;
import com.mediaportal.dto.podcast.EpisodeResponse;
import com.mediaportal.service.EpisodeService;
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
@RequestMapping("/api/podcasts/{podcastId}/episodes")
public class EpisodeController {

    private final EpisodeService episodeService;

    public EpisodeController(EpisodeService episodeService) {
        this.episodeService = episodeService;
    }

    @GetMapping
    public List<EpisodeResponse> getAll(@PathVariable Long podcastId) {
        return episodeService.findAll(podcastId);
    }

    @GetMapping("/{episodeId}")
    public EpisodeResponse getById(@PathVariable Long podcastId, @PathVariable Long episodeId) {
        return episodeService.findById(podcastId, episodeId);
    }

    @PostMapping
    public ResponseEntity<EpisodeResponse> create(@PathVariable Long podcastId,
                                                  @Valid @RequestBody EpisodeRequest request) {
        EpisodeResponse created = episodeService.create(podcastId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{episodeId}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{episodeId}")
    public EpisodeResponse update(@PathVariable Long podcastId,
                                  @PathVariable Long episodeId,
                                  @Valid @RequestBody EpisodeRequest request) {
        return episodeService.update(podcastId, episodeId, request);
    }

    @DeleteMapping("/{episodeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long podcastId, @PathVariable Long episodeId) {
        episodeService.delete(podcastId, episodeId);
    }
}
