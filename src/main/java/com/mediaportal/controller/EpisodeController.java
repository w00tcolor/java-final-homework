package com.mediaportal.controller;

import static com.mediaportal.config.OpenApiConfig.BAD_REQUEST;
import static com.mediaportal.config.OpenApiConfig.CONFLICT;
import static com.mediaportal.config.OpenApiConfig.NOT_FOUND;

import com.mediaportal.dto.podcast.EpisodeRequest;
import com.mediaportal.dto.podcast.EpisodeResponse;
import com.mediaportal.service.EpisodeService;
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
@RequestMapping("/api/podcasts/{podcastId}/episodes")
@Tag(name = "Эпизоды подкастов", description = "Управление эпизодами конкретного подкаста")
public class EpisodeController {

    private final EpisodeService episodeService;

    public EpisodeController(EpisodeService episodeService) {
        this.episodeService = episodeService;
    }

    @GetMapping
    @Operation(summary = "Список эпизодов подкаста", description = "Эпизоды отсортированы по номеру.")
    @ApiResponse(responseCode = "200", description = "Список эпизодов")
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public List<EpisodeResponse> getAll(@PathVariable Long podcastId) {
        return episodeService.findAll(podcastId);
    }

    @GetMapping("/{episodeId}")
    @Operation(summary = "Получить эпизод",
            description = "Эпизод ищется только среди эпизодов указанного подкаста.")
    @ApiResponse(responseCode = "200", description = "Эпизод найден")
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public EpisodeResponse getById(@PathVariable Long podcastId, @PathVariable Long episodeId) {
        return episodeService.findById(podcastId, episodeId);
    }

    @PostMapping
    @Operation(summary = "Добавить эпизод", description = "Номер эпизода должен быть свободен в этом подкасте.")
    @ApiResponse(responseCode = "201", description = "Эпизод добавлен, его адрес — в заголовке Location")
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = CONFLICT)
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
    @Operation(summary = "Обновить эпизод",
            description = "Заменяет все поля эпизода. Новый номер должен быть свободен в этом подкасте.")
    @ApiResponse(responseCode = "200", description = "Эпизод обновлён")
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = CONFLICT)
    public EpisodeResponse update(@PathVariable Long podcastId,
                                  @PathVariable Long episodeId,
                                  @Valid @RequestBody EpisodeRequest request) {
        return episodeService.update(podcastId, episodeId, request);
    }

    @DeleteMapping("/{episodeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить эпизод")
    @ApiResponse(responseCode = "204", description = "Эпизод удалён")
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public void delete(@PathVariable Long podcastId, @PathVariable Long episodeId) {
        episodeService.delete(podcastId, episodeId);
    }
}
