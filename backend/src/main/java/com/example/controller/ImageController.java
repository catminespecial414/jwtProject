package com.example.controller;

import com.example.Utils.Const;
import com.example.entity.RestBean;
import com.example.service.ImageService;
import jakarta.annotation.Resource;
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
                                   @RequestAttribute(Const.ATTR_USER_ID)int id) throws IOException {
        if(file.getSize() > 1025*1025*5){
            return RestBean.failure(400, "the image size is to large!");
        }
        String avatar = imageService.uploadAvatar(file, id);

        if(avatar == null){
            return RestBean.failure(400, "image upload error!");
        }
        else {
            log.info("image upload success {}", file.getSize());
            return RestBean.success(avatar);
        }

    }
}
