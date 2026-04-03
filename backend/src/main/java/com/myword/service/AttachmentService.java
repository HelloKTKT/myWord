package com.myword.service;

import com.myword.entity.Attachment;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface AttachmentService {
    Attachment save(Attachment attachment, MultipartFile file);
    List<Attachment> findByArticleId(Long articleId);
    Attachment findById(Long id);
    void delete(Long id);
}
