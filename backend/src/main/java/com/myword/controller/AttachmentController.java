package com.myword.controller;

import com.myword.entity.Attachment;
import com.myword.service.AttachmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

@RestController
@RequestMapping("/api/attachments")
public class AttachmentController {

    @Autowired
    private AttachmentService attachmentService;

    // 根据文章ID获取附件列表
    @GetMapping("/article/{articleId}")
    public ResponseEntity<List<Attachment>> getAttachmentsByArticle(@PathVariable Long articleId) {
        List<Attachment> attachments = attachmentService.findByArticleId(articleId);
        return new ResponseEntity<>(attachments, HttpStatus.OK);
    }

    // 上传附件
    @PostMapping("/upload")
    public ResponseEntity<Attachment> uploadAttachment(
            @RequestParam("file") MultipartFile file,
            @RequestParam("articleId") Long articleId) {
        Attachment attachment = new Attachment();
        // 设置文章ID
        // 这里需要从服务层获取文章对象并设置，暂时简化处理
        Attachment savedAttachment = attachmentService.save(attachment, file);
        if (savedAttachment != null) {
            return new ResponseEntity<>(savedAttachment, HttpStatus.CREATED);
        }
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // 下载附件
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long id) {
        Attachment attachment = attachmentService.findById(id);
        if (attachment != null) {
            File file = new File(attachment.getPath());
            if (file.exists()) {
                Resource resource = new FileSystemResource(file);
                HttpHeaders headers = new HttpHeaders();
                headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + attachment.getName());
                headers.add(HttpHeaders.CONTENT_TYPE, attachment.getType());
                headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(attachment.getSize()));
                return ResponseEntity.ok()
                        .headers(headers)
                        .contentLength(attachment.getSize())
                        .contentType(MediaType.parseMediaType(attachment.getType()))
                        .body(resource);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // 删除附件
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAttachment(@PathVariable Long id) {
        attachmentService.delete(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
