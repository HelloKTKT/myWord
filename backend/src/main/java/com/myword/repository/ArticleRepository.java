package com.myword.repository;

import com.myword.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {
    List<Article> findByCategoryId(Long categoryId);

    @Query("SELECT a FROM Article a WHERE a.title LIKE %:keyword%")
    List<Article> findByTitleContaining(@Param("keyword") String keyword);

    List<Article> findByAuthorId(Long authorId);
}
