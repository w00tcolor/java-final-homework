package com.mediaportal.controller;

import com.mediaportal.dto.podcast.PodcastCreateRequest;
import com.mediaportal.dto.podcast.PodcastResponse;
import com.mediaportal.dto.podcast.PodcastUpdateRequest;
import com.mediaportal.service.PodcastService;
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
@RequestMapping("/api/podcasts")
public class PodcastController {

    private final PodcastService podcastService;

    public PodcastController(PodcastService podcastService) {
        this.podcastService = podcastService;
    }

    @GetMapping
    public List<PodcastResponse> getAll() {
        return podcastService.findAll();
    }

    @GetMapping("/{id}")
    public PodcastResponse getById(@PathVariable Long id) {
        return podcastService.findById(id);
    }

    @PostMapping
    public ResponseEntity<PodcastResponse> create(@Valid @RequestBody PodcastCreateRequest request) {
        PodcastResponse created = podcastService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public PodcastResponse update(@PathVariable Long id, @Valid @RequestBody PodcastUpdateRequest request) {
        return podcastService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        podcastService.delete(id);
    }
}
