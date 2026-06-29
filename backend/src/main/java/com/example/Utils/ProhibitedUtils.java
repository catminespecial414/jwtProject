package com.example.Utils;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class ProhibitedUtils {

    private static final String filePath = "./prohibited.json";
    private static List<String> prohibitedWords;

    @PostConstruct
    private void init() {
        try (FileInputStream stream = new FileInputStream(filePath)) {
            JSONArray array = JSONArray.parse(new String(stream.readAllBytes()));
            prohibitedWords = array.toList(String.class);
        } catch (IOException e) {
            prohibitedWords = new ArrayList<>();
            log.info("初始化违禁词列表失败", e);
        }
    }

    public boolean containsProhibitedWord(JSONObject object) {
        for (String word : prohibitedWords) {
            for (Object o : object.getJSONArray("ops")) {
                String text = JSONObject.from(o).getString("insert");
                if(text.contains(word)) {
                    return true;
                }
            }
        }
        return false;
    }
    public boolean containsProhibitedWord(String content) {
        for (String word : prohibitedWords) {
            for(String s: content.split("\\s+")){
                if(s.contains(word)) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<String> getProhibitedWords() {
        return prohibitedWords;
    }

    public void setProhibitedWord(List<String>  words) {
        prohibitedWords = words;
        try(FileOutputStream stream = new FileOutputStream(filePath)){
            stream.write(JSONArray.toJSONString(words).getBytes());
        } catch (Exception e) {
            log.error("保存违禁词列表失败", e);
        }
    }

}
