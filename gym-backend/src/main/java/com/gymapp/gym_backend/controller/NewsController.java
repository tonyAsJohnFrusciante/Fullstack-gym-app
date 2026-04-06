package com.gymapp.gym_backend.controller;

import com.gymapp.gym_backend.controller.dto.CreateNewsRequest;
import com.gymapp.gym_backend.controller.dto.NewsResponse;
import com.gymapp.gym_backend.controller.dto.UpdateNewsRequest;
import com.gymapp.gym_backend.entity.News;
import com.gymapp.gym_backend.entity.User;
import com.gymapp.gym_backend.repository.UserRepository;
import com.gymapp.gym_backend.service.NewsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsService newsService;
    private final UserRepository userRepository;

    public NewsController(NewsService newsService, UserRepository userRepository) {
        this.newsService = newsService;
        this.userRepository = userRepository;
    }

    // GET all news (both admin and members can view)
    @GetMapping
    public List<NewsResponse> getAllNews() {
        return newsService.getAllNews().stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET single news by ID
    @GetMapping("/{id}")
    public NewsResponse getNewsById(@PathVariable Long id) {
        News news = newsService.getNewsById(id);
        return mapToResponse(news);
    }

    // POST create news (admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public NewsResponse createNews(
            @RequestBody CreateNewsRequest request,
            Authentication authentication
    ) {
        User author = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        News news = newsService.createNews(
                request.title(),
                request.content(),
                author
        );

        return mapToResponse(news);
    }

    // PUT update news (admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public NewsResponse updateNews(
            @PathVariable Long id,
            @RequestBody UpdateNewsRequest request
    ) {
        News news = newsService.updateNews(id,request.title(), request.content());
        return mapToResponse(news);
    }

    // DELETE news (admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return ResponseEntity.ok("News deleted successfully");
    }

    // ====== HELPER METHOD ======
    private NewsResponse mapToResponse(News news) {
        return new NewsResponse(
                news.getId(),
                news.getTitle(),
                news.getContent(),
                news.getCreatedAt(),
                news.getAuthor().getName() + " " + news.getAuthor().getLastName()
        );
    }
}
