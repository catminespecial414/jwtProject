package com.example.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.Utils.Const;
import com.example.Utils.FlowUtils;
import com.example.entity.dto.Account;
import com.example.entity.dto.CacheImage;
import com.example.mapper.AccountMapper;
import com.example.mapper.CacheImageStoreMapper;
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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
public class ImageServiceImpl extends ServiceImpl<CacheImageStoreMapper, CacheImage> implements ImageService {

    @Value("${minio.bucket}")
    String bucket;

    @Resource
    MinioClient minioClient;

    @Resource
    AccountMapper accountMapper;

    @Resource
    FlowUtils flowUtils;

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd/HH:mm:ss");


    @Override
    public String uploadAvatar(MultipartFile file, int id) throws Exception {
        String imageName = UUID.randomUUID().toString().replaceAll("-", "");
        imageName = "/avatar/" +  imageName;
        //向尝试把该用户之前上传的图片删掉
        String avatar = accountMapper.selectById(id).getAvatar();
        this.deleteOldAvatar(avatar);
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
            throw new RuntimeException(e);
        }
        return null;
    }

    @Override
    public String uploadCacheImage(MultipartFile file, int id) throws IOException {
        if(!flowUtils.limitPeriodCounterCheck(Const.FORUM_IMAGE + id, 20, 3600))
            return null;
        String imageName = UUID.randomUUID().toString().replaceAll("-", "");
        Date date = new Date();
        imageName = "/cache" + sdf.format(date) + "/" + imageName;
        PutObjectArgs args = PutObjectArgs.builder()
                .bucket(bucket)
                .stream(file.getInputStream(), file.getSize(), -1)
                .object(imageName)
                .build();
        try {
            minioClient.putObject(args);
            String username = accountMapper.selectById(id).getUsername();
            //默认level为0
            //TODO:后期可能会根据level定期删除缓存
            if(this.save(new CacheImage(id, 0, username, imageName, date, (int) file.getSize())));
            return imageName;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String uploadImage(MultipartFile file, int id) throws IOException {
        return "";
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

    private void deleteOldAvatar(String avatar) throws Exception {
        if (avatar != null && !avatar.isEmpty()) {
            RemoveObjectArgs removeObjectArgs = RemoveObjectArgs.builder().bucket("demo").object(avatar).build();
            minioClient.removeObject(removeObjectArgs);
        }
    }
}
