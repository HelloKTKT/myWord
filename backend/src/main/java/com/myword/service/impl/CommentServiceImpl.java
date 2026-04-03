package com.myword.service.impl;

import com.myword.entity.Comment;
import com.myword.repository.CommentRepository;
import com.myword.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Override
    public Comment save(Comment comment) {
        if (comment.getId() == null) {
            comment.setCreateTime(LocalDateTime.now());
        }
        return commentRepository.save(comment);
    }

    @Override
    public List<Comment> findByArticleId(Long articleId) {
        return commentRepository.findByArticleId(articleId);
    }

    @Override
    public void delete(Long id) {
        commentRepository.deleteById(id);
    }
}
