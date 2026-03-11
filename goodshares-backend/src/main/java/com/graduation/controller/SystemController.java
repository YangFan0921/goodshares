package com.graduation.controller;

import com.graduation.config.UploadPathResolver;
import com.graduation.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@Slf4j
public class SystemController {

    @Resource
    IUserService userService;
    @Resource
    private UploadPathResolver uploadPathResolver;

    @org.springframework.beans.factory.annotation.Value("${app.base-url}")
    private String baseUrl;

    @PostMapping("/upload/file")
    public String uploadFile(MultipartFile imageFile) throws IOException {
        String fileName = requireUploadFileName(imageFile);
        String suffix = fileName.substring(fileName.lastIndexOf("."));
        File uploadParentFile = uploadPathResolver.getUploadDir();
        uploadParentFile.mkdirs();
        fileName = UUID.randomUUID() + suffix;
        File uploadFile = new File(uploadParentFile, fileName);
        String url = null;
        try {
            imageFile.transferTo(uploadFile);
            url = baseUrl + "/upload/" + fileName;
            log.debug("保存的实际路径为:{}", uploadFile.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return url;
    }

    @PostMapping("/upload/avatar")
    public String uploadAvatar(MultipartFile file) throws IOException {
        String url = userService.uploadAvatar(file);
        return url;
    }

    private String requireUploadFileName(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        String fileName = file.getOriginalFilename();
        if (!StringUtils.hasText(fileName) || !fileName.contains(".")) {
            throw new IllegalArgumentException("上传文件格式不正确");
        }
        return fileName;
    }
}
