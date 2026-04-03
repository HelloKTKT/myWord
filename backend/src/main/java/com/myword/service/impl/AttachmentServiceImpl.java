package com.myword.service.impl;

import com.myword.entity.Attachment;
import com.myword.repository.AttachmentRepository;
import com.myword.service.AttachmentService;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Service
public class AttachmentServiceImpl implements AttachmentService {

    @Autowired
    private AttachmentRepository attachmentRepository;

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public Attachment save(Attachment attachment, MultipartFile file) {
        try {
            // 确保上传目录存在
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 生成文件名
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            String filePath = uploadPath + File.separator + fileName;

            // 保存文件
            File dest = new File(filePath);
            FileUtils.writeByteArrayToFile(dest, file.getBytes());

            // 设置附件信息
            attachment.setName(file.getOriginalFilename());
            attachment.setPath(filePath);
            attachment.setType(file.getContentType());
            attachment.setSize(file.getSize());

            // 保存到数据库
            return attachmentRepository.save(attachment);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Attachment> findByArticleId(Long articleId) {
        return attachmentRepository.findByArticleId(articleId);
    }

    @Override
    public Attachment findById(Long id) {
        return attachmentRepository.findById(id).orElse(null);
    }

    @Override
    public void delete(Long id) {
        Attachment attachment = attachmentRepository.findById(id).orElse(null);
        if (attachment != null) {
            // 删除文件
            File file = new File(attachment.getPath());
            if (file.exists()) {
                file.delete();
            }
            // 删除数据库记录
            attachmentRepository.deleteById(id);
        }
    }
}
