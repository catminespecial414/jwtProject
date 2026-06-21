package com.example.entity.vo.response;

import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.Date;

@Data
public class CommentVO {
    int tid;
    int quote;
    String content;
    Date date;
    User user;
    Long comments;
    @Data
    public static class User {
        Integer id;
        String username;
        String avatar;
        Integer sex;
    }
}
