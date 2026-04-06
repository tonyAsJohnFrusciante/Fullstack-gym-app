package com.gymapp.gym_backend.service;

import com.gymapp.gym_backend.entity.News;
import com.gymapp.gym_backend.entity.User;

import java.util.List;

public interface NewsService {
    List<News> getAllNews();
    News getNewsById(Long id);
    News createNews(String title, String content, User author);
    News updateNews(Long id, String title, String content);
    void deleteNews(Long id);
}
