package com.gymapp.gym_backend.service.impl;

import com.gymapp.gym_backend.entity.News;
import com.gymapp.gym_backend.entity.User;
import com.gymapp.gym_backend.repository.NewsRepository;
import com.gymapp.gym_backend.service.NewsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NewsServiceImpl implements NewsService {

    private final NewsRepository newsRepository;

    public NewsServiceImpl(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

    @Override
    public List<News> getAllNews() {
        return newsRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public News getNewsById(Long id) {
        return newsRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("News not found"));
    }

    @Override
    @Transactional
    public News createNews(String title, String content, User author) {
        News news = new News(title, content, author);
        return newsRepository.save(news);
    }

    @Override
    @Transactional
    public News updateNews(Long id, String title, String content) {
        News news= getNewsById(id);
        news.setTitle(title);
        news.setContent(content);
        return newsRepository.save(news);
    }

    @Override
    @Transactional
    public void deleteNews(Long id) {
        newsRepository.deleteById(id);
    }
}
