package com.mediaportal.controller;

import static com.mediaportal.config.OpenApiConfig.BAD_REQUEST;
import static com.mediaportal.config.OpenApiConfig.NOT_FOUND;

import com.mediaportal.dto.article.ArticleRequest;
import com.mediaportal.dto.article.ArticleResponse;
import com.mediaportal.service.ArticleService;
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
@RequestMapping("/api/articles")
@Tag(name = "Статьи", description = "Управление статьями")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    @Operation(summary = "Список статей", description = "Возвращает все статьи, сначала самые новые.")
    @ApiResponse(responseCode = "200", description = "Список статей")
    public List<ArticleResponse> getAll() {
        return articleService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить статью")
    @ApiResponse(responseCode = "200", description = "Статья найдена")
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public ArticleResponse getById(@PathVariable Long id) {
        return articleService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Создать статью",
            description = "Если дата публикации не указана, статья публикуется текущим временем.")
    @ApiResponse(responseCode = "201", description = "Статья создана, её адрес — в заголовке Location")
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody ArticleRequest request) {
        ArticleResponse created = articleService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить статью",
            description = "Заменяет все поля статьи. Если дата публикации не указана, сохраняется прежняя.")
    @ApiResponse(responseCode = "200", description = "Статья обновлена")
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public ArticleResponse update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return articleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить статью")
    @ApiResponse(responseCode = "204", description = "Статья удалена")
    @ApiResponse(responseCode = "404", ref = NOT_FOUND)
    public void delete(@PathVariable Long id) {
        articleService.delete(id);
    }
}
