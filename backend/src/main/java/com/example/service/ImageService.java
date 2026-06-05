package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.dto.CacheImage;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;

public interface ImageService extends IService<CacheImage> {
    String uploadAvatar(MultipartFile file, int id) throws Exception;

    String uploadCacheImage(MultipartFile file, int id) throws IOException;

    String uploadImage(MultipartFile file, int id) throws IOException;

    void fetchImageFromMinio(OutputStream stream, String ImagePath) throws Exception;
}
