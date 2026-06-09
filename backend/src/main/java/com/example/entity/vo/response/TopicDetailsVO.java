package com.example.entity.vo.response;

import lombok.Data;

import java.util.Date;

@Data
public class TopicDetailsVO {
    Integer id;
    String title;
    String content;
    Integer type;
    Date time;
    User user;
    @Data
    public static class User {
        Integer id;
        String username;
        String phone;
        String avatar;
        String email;
        String wx;
        String qq;
        String description;
        boolean sex;
    }
}
