package com.example.entity.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
@Builder
@TableName("db_topic_interact")
public class Interact {
    Integer tid;
    Integer uid;
    //虽然state === false时会从数据库中删除,但还是保留了该属性
    Boolean state;
    String type;
    Date time;

    public String toKey() {
        return tid + ":" + uid;
    }

    public static Interact parseRedisToInteract(String key, String type, Boolean state) {
        String[] strings = key.split(":");
        return Interact.builder()
                .tid(Integer.parseInt(strings[0]))
                .uid(Integer.parseInt(strings[1]))
                .state(state)
                .type(type)
                .time(new Date())
                .build();
    }
}
