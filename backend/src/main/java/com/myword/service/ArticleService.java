package com.myword.service;

import com.myword.entity.Article;
import java.util.List;

public interface ArticleService {
    Article save(Article article);
    Article findById(Long id);
    List<Article> findAll();
    List<Article> findByCategoryId(Long categoryId);
    List<Article> searchByTitle(String keyword);
    List<Article> findByAuthorId(Long authorId);
    void delete(Long id);
}
