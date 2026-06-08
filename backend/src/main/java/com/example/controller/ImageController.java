package com.example.controller;

import com.example.Utils.Const;
import com.example.entity.RestBean;
import com.example.service.ImageService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/api/image")
public class ImageController {
    @Resource
    ImageService imageService;

    @PostMapping("/avatar")
    public RestBean<String> uploadAvatar(@RequestParam("file")MultipartFile file,
                                   @RequestAttribute(Const.ATTR_USER_ID)int id) throws Exception {
        if(file.getSize() > 1024*1024*5){
            return RestBean.failure(400, "the image size is to large!");
        }
        String avatar = imageService.uploadAvatar(file, id);

        if(avatar == null){
            return RestBean.failure(400, "image upload error!");
        }
        else {
            return RestBean.success(avatar);
        }
    }

    //用于发帖的上传
    @PostMapping("/cache")
    public RestBean<String> uploadCacheImage(@RequestParam("file")MultipartFile file,
                                             @RequestAttribute(Const.ATTR_USER_ID)int id, HttpServletResponse response) throws IOException {
        if(file.getSize() > Const.PICTURE_MAX_LENGTH){
            return RestBean.failure(400, "the image size is to large!");
        }
        String image = imageService.uploadCacheImage(file, id);

        if(image == null){
            response.setStatus(400);
            return RestBean.failure(400, "image upload error!");
        }
        else {
            return RestBean.success(image);
        }
    }

    //用于图库的上传
    @PostMapping("/image")
    public RestBean<String> uploadImage(@RequestParam("file")MultipartFile file,
                                        @RequestAttribute(Const.ATTR_USER_ID)int id) throws IOException {
        if(file.getSize() > Const.PICTURE_MAX_LENGTH){
            return RestBean.failure(400, "the image size is to large!");
        }
        String avatar = imageService.uploadImage(file, id);

        if(avatar == null){
            return RestBean.failure(400, "image upload error!");
        }
        else {
            return RestBean.success(avatar);
        }
    }
}
