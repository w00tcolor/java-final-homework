package com.mediaportal.controller;

import static com.mediaportal.config.OpenApiConfig.BAD_REQUEST;
import static com.mediaportal.config.OpenApiConfig.NOT_FOUND;

import com.mediaportal.dto.podcast.PodcastCreateRequest;
import com.mediaportal.dto.podcast.PodcastResponse;
import com.mediaportal.dto.podcast.PodcastUpdateRequest;
import com.mediaportal.service.PodcastService;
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
@RequestMapping("/api/podcasts")
@Tag(name = "Подкасты", description = "Управление подкастами")
public class PodcastController {

    private final PodcastService podcastService;

    public PodcastController(PodcastService podcastService) {
        this.podcastService = podcastService;
    }

    @GetMapping
    @Operation(summary = "Список подкастов", description = "Возвращает все подкасты вместе с эпизодами.")
    @ApiResponse(responseCode = "200", description = "Список подкастов")
    public List<PodcastResponse> getAll() {
        return podcastService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить подкаст", description = "Возвращает подкаст с эпизодами, отсортированными по номеру.")
    @ApiResponse(responseCode = "200", description = "Подкаст найден")
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public PodcastResponse getById(@PathVariable Long id) {
        return podcastService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Создать подкаст",
            description = "Создаёт подкаст; эпизоды можно передать сразу. Номера эпизодов не должны повторяться.")
    @ApiResponse(responseCode = "201", description = "Подкаст создан, его адрес — в заголовке Location")
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    public ResponseEntity<PodcastResponse> create(@Valid @RequestBody PodcastCreateRequest request) {
        PodcastResponse created = podcastService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить подкаст",
            description = "Изменяет заголовок подкаста. Эпизоды не затрагиваются — для них есть отдельные эндпоинты.")
    @ApiResponse(responseCode = "200", description = "Подкаст обновлён")
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public PodcastResponse update(@PathVariable Long id, @Valid @RequestBody PodcastUpdateRequest request) {
        return podcastService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить подкаст", description = "Удаляет подкаст вместе со всеми его эпизодами.")
    @ApiResponse(responseCode = "204", description = "Подкаст удалён")
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public void delete(@PathVariable Long id) {
        podcastService.delete(id);
    }
}
