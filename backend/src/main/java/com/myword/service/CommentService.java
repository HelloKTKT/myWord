package com.myword.service;

import com.myword.entity.Comment;
import java.util.List;

public interface CommentService {
    Comment save(Comment comment);
    List<Comment> findByArticleId(Long articleId);
    void delete(Long id);
}
