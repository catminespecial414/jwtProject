package com.example.controller;

import com.alibaba.fastjson2.JSONArray;
import com.example.service.AiService;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Resource
    AiService aiService;

    @PostMapping(value = "/get-answer", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter getAnswer(@RequestBody JSONArray content) {
        return aiService.getAnswer(content);
    }
}
