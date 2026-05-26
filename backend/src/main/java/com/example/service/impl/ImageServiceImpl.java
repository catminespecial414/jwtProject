package com.example.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.entity.dto.Account;
import com.example.mapper.AccountMapper;
import com.example.service.ImageService;
import io.minio.*;
import io.minio.errors.*;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;
import java.util.UUID;

@Slf4j
@Service
public class ImageServiceImpl implements ImageService {

    @Value("${minio.bucket}")
    String bucket;

    @Resource
    MinioClient minioClient;

    @Resource
    AccountMapper accountMapper;

    @Override
    public String uploadAvatar(MultipartFile file, int id) throws IOException {
        String imageName = UUID.randomUUID().toString().replaceAll("-", "");
        imageName = "/avatar/" +  imageName;
        //upload the image to minio
        PutObjectArgs args = PutObjectArgs.builder()
                .bucket(bucket)
                .stream(file.getInputStream(), file.getSize(), -1)
                .object(imageName)
                .build();
        try {
            minioClient.putObject(args);
            if(accountMapper.update(null, Wrappers.<Account>update().eq("id", id).set("avatar", imageName)) > 0){
                return imageName;
            }
        } catch (Exception e) {
            log.info("image upload error {}", e.getMessage());
            throw new RuntimeException(e);
        }
        return null;
    }

    @Override
    public void fetchImageFromMinio(OutputStream stream, String imagePath) throws Exception {
        GetObjectArgs args = GetObjectArgs.builder()
                .bucket(bucket)
                .object(imagePath)
                .build();
        GetObjectResponse object = minioClient.getObject(args);
        IOUtils.copy(object, stream);

    }
}
