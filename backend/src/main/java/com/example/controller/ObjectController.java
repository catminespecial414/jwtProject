package com.example.controller;

import com.example.entity.RestBean;
import com.example.service.ImageService;
import io.minio.errors.ErrorResponseException;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class ObjectController {

    @Resource
    ImageService imageService;

    @GetMapping("/image/**")
    public void fetchImage(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Type", "image/jpeg");
        String imagePath = request.getServletPath().substring(7);
        ServletOutputStream stream = response.getOutputStream();
        if (imagePath.length() < 13){
            //路径问题 404
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            stream.println(RestBean.failure(400, "Not Found").toString());
        }else {
            try {
                imageService.fetchImageFromMinio(stream, imagePath);
                response.setHeader("Cache-Control", "max-age=2592000");
            } catch (ErrorResponseException e) {
                if("NoSuchKey".equals(e.errorResponse().code())){
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    stream.println(RestBean.failure(400, "Not Found").toString());
                }
                else {
                    log.error(e.getMessage());
                }
            }
        }
    }
}
