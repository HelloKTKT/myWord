package com.myword.service.impl;

import com.myword.entity.Article;
import com.myword.repository.ArticleRepository;
import com.myword.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleRepository articleRepository;

    @Override
    public Article save(Article article) {
        if (article.getId() == null) {
            article.setCreateTime(LocalDateTime.now());
        } else {
            // 确保createTime不为null
            if (article.getCreateTime() == null) {
                article.setCreateTime(LocalDateTime.now());
            }
            article.setUpdateTime(LocalDateTime.now());
        }
        return articleRepository.save(article);
    }

    @Override
    public Article findById(Long id) {
        return articleRepository.findById(id).orElse(null);
    }

    @Override
    public List<Article> findAll() {
        return articleRepository.findAll();
    }

    @Override
    public List<Article> findByCategoryId(Long categoryId) {
        return articleRepository.findByCategoryId(categoryId);
    }

    @Override
    public List<Article> searchByTitle(String keyword) {
        return articleRepository.findByTitleContaining(keyword);
    }

    @Override
    public List<Article> findByAuthorId(Long authorId) {
        return articleRepository.findByAuthorId(authorId);
    }

    @Override
    public void delete(Long id) {
        articleRepository.deleteById(id);
    }
}
