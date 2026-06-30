package com.example.service.impl;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.example.service.AiService;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class AiServiceImpl implements AiService {
    @Resource
    DeepSeekChatModel model;

    @Override
    public SseEmitter getAnswer(JSONArray context) {
        SseEmitter emitter = new SseEmitter(3000L);

        List<Message> list = context.stream().<Message>map(item -> {
            JSONObject jsonObject = JSONObject.from(item);
            return switch (jsonObject.getString("type")) {
                case "user" -> new UserMessage(jsonObject.getString("text"));
                case "assistant" -> new AssistantMessage(jsonObject.getString("text"));
                default -> throw new RuntimeException("未知类型");
            };
        }).toList();

        Prompt prompt = new Prompt(list.toArray(new Message[0]));
        Flux<ChatResponse> flux = model.stream(prompt);

        flux.subscribe(response -> {
            String text = response.getResult().getOutput().getText();
            try {
                if(text != null && !text.isEmpty()){
                    emitter.send(text);
                }
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        }, emitter::completeWithError, emitter::complete);

        return emitter;
    }
}
