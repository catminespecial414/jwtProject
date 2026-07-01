package com.example.entity.dto;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;
import java.util.Objects;

@Data
@TableName("db_topic")
public class Topic {
    @TableId(type = IdType.AUTO)
    Integer id;
    String title;
    String content;
    Integer uid;
    Integer type;
    Date time;
    Integer top;
    Integer locked;
    Integer invisible;
    String intro;

    public static String recreateIntro(JSONObject content){
        StringBuilder builder = new StringBuilder();
        JSONArray ops = content.getJSONArray("ops");
        for(Object obj : ops){
            Object insert = JSONObject.from(obj).get("insert");
            if (insert instanceof String text) {
                builder.append(text);
            }
        }
        return builder.toString();
    }

    public void createIntro(){
        intro = recreateIntro(JSONObject.parseObject(content));
    }

}
